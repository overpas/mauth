#!/usr/bin/env python3
from __future__ import annotations

import argparse
import itertools
import json
import os
import re
import shutil
import signal
import subprocess
import tempfile
import threading
import time
from pathlib import Path


IOS_STARTED = re.compile(r"Test Case '.+' started")
IOS_FINISHED = re.compile(r"Test Case '.+' (?:passed|failed)")
STILLS = 8
XCRESULT_SUFFIX = re.compile(r"(?:_\d+_[0-9A-Fa-f-]{36})?\.(?:png|jpe?g)$", re.IGNORECASE)
IMAGE_TYPES = {"image/png", "image/jpeg"}
IMAGE_SUFFIXES = {".png", ".jpeg", ".jpg"}
TAIL_SECONDS = 0.8
APP_SIMILARITY = 0.6
START_SIMILARITY = 0.9
SIMILARITY_FPS = 10
MIN_ENTROPY = 0.1
APP_RUN = 3
SSIM_SCORE = re.compile(r"All:([0-9.]+)")
ENTROPY = re.compile(r"normalized_entropy\.normal\.Y=([0-9.]+)")
ENCODE = ["-an", "-c:v", "libx264", "-preset", "veryfast", "-crf", "28", "-pix_fmt", "yuv420p", "-movflags", "+faststart"]
ANDROID_STEP_SCREENSHOTS = "-Pandroid.testInstrumentationRunnerArguments.stepScreenshots=true"
IOS_STEP_SCREENSHOTS = {"TEST_RUNNER_STEP_SCREENSHOTS": "1"}
TEST_TIMEOUT = 2700


class Recording:

    def __init__(self):
        self.process = None
        self.started = None
        self.finished = None
        self.lock = threading.Lock()

    def begin(self, command, env):
        with self.lock:
            if self.process is None:
                self.process = subprocess.Popen(command, stdin=subprocess.DEVNULL, stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, env=env)
                self.started = time.monotonic()

    def end(self):
        with self.lock:
            if self.process is not None:
                self.finished = time.monotonic()

    def duration(self):
        if self.started is None or self.finished is None:
            return None
        return self.finished - self.started + TAIL_SECONDS


def ffmpeg(*arguments):
    subprocess.run(["ffmpeg", "-y", "-loglevel", "error", *arguments], check=True)


def finish_media(raw, out, label, duration):
    video = out / f"{label}.mp4"
    trim = ["-t", f"{duration:.2f}"] if duration else []
    ffmpeg("-i", str(raw), *trim, "-vf", "scale='min(720,iw)':-2", *ENCODE, str(video))
    ffmpeg("-i", str(video), "-vf", "select='eq(n,0)+gt(scene,0.25)'", "-fps_mode", "vfr", "-frames:v", str(STILLS), str(out / f"{label}-%02d.png"))
    ffmpeg("-sseof", "-0.3", "-i", str(video), "-frames:v", "1", "-update", "1", str(out / f"{label}-last.png"))
    raw.unlink()
    return video, sorted(out.glob(f"{label}-*.png"))


def similarity(video, still):
    graph = (
        f"[0]fps={SIMILARITY_FPS},scale=160:288,format=gray,setsar=1[video];"
        "[1]scale=160:288,format=gray,setsar=1[still];"
        "[video][still]ssim=stats_file=-"
    )
    result = subprocess.run(
        ["ffmpeg", "-loglevel", "error", "-i", str(video), "-i", str(still), "-lavfi", graph, "-f", "null", "-"],
        check=False,
        capture_output=True,
        text=True,
    )
    return [float(score) for score in SSIM_SCORE.findall(result.stdout)] if result.returncode == 0 else []


def entropy(video):
    result = subprocess.run(
        ["ffmpeg", "-loglevel", "error", "-i", str(video), "-vf", f"fps={SIMILARITY_FPS},scale=160:288,format=gray,entropy,metadata=print:file=-", "-f", "null", "-"],
        check=True,
        capture_output=True,
        text=True,
    )
    return [float(value) for value in ENTROPY.findall(result.stdout)]


def app_span(video, stills):
    best = []
    for still in stills:
        scores = similarity(video, still)
        best = [max(pair) for pair in itertools.zip_longest(best, scores, fillvalue=0.0)]
    shown = [score >= APP_SIMILARITY and detail >= MIN_ENTROPY for score, detail in zip(best, entropy(video))]
    runs = [index for index in range(len(shown) - APP_RUN + 1) if all(shown[index:index + APP_RUN])]
    starts = [index for index in runs if best[index] >= START_SIMILARITY]
    return (starts[0] / SIMILARITY_FPS, (runs[-1] + APP_RUN - 1) / SIMILARITY_FPS) if starts else None


def trim_to_app(video, stills):
    span = app_span(video, stills)
    if span is None:
        return
    start, end = span
    trimmed = video.with_name(f"{video.stem}-trimmed.mp4")
    ffmpeg("-ss", f"{start:.2f}", "-i", str(video), "-t", f"{end - start:.2f}", *ENCODE, str(trimmed))
    trimmed.replace(video)


def allure_step_shots(results, out, label):
    shots = []

    def walk(node):
        for child in node.get("steps", []):
            for attachment in child.get("attachments", []):
                if attachment.get("type") in IMAGE_TYPES:
                    shots.append((results / attachment["source"], child["name"]))
            walk(child)

    for result in sorted(results.glob("*-result.json")):
        walk(read_result(result))
    return keep_step_shots(shots, out, label)


def read_result(path):
    try:
        return json.loads(path.read_text(encoding="utf-8"))
    except ValueError:
        return {}


def xcresult_step_shots(exported, out, label):
    manifest = exported / "manifest.json"
    if not manifest.exists():
        return []
    attachments = [
        attachment
        for test in json.loads(manifest.read_text(encoding="utf-8"))
        for attachment in test.get("attachments", [])
        if Path(attachment["exportedFileName"]).suffix.lower() in IMAGE_SUFFIXES
    ]
    attachments.sort(key=lambda attachment: attachment.get("timestamp", 0))
    shots = [(exported / attachment["exportedFileName"], step_name(attachment["suggestedHumanReadableName"])) for attachment in attachments]
    return keep_step_shots(shots, out, label)


def step_name(readable):
    return XCRESULT_SUFFIX.sub("", readable)


def keep_step_shots(shots, out, label):
    kept = []
    for index, (source, caption) in enumerate((shot for shot in shots if shot[0].exists()), start=1):
        target = out / f"{label}-step-{index:02d}{source.suffix.lower()}"
        shutil.copyfile(source, target)
        kept.append((target, caption))
    return kept


def use_step_shots(stills, shots):
    if not shots:
        return stills, {}
    for still in stills:
        still.unlink()
    return [shot for shot, _ in shots], {shot.name: caption for shot, caption in shots}


def export_xcresult(xcresult, env):
    exported = Path(tempfile.mkdtemp(prefix="ff-xcresult-"))
    subprocess.run(
        ["xcrun", "xcresulttool", "export", "attachments", "--path", str(xcresult), "--output-path", str(exported)],
        env=env,
        check=False,
        capture_output=True,
    )
    return exported


def stream(process, log, on_line):
    with open(log, "a", encoding="utf-8", errors="replace") as handle:
        for line in process.stdout:
            handle.write(line)
            on_line(line)


def stop_group(process):
    try:
        os.killpg(process.pid, signal.SIGTERM)
        process.wait(timeout=30)
    except subprocess.TimeoutExpired:
        os.killpg(process.pid, signal.SIGKILL)
        process.wait()
    except ProcessLookupError:
        pass


def run_test(command, root, log, env):
    with open(log, "a", encoding="utf-8", errors="replace") as handle:
        handle.write(f"$ {' '.join(command)}\n")
        handle.flush()
        process = subprocess.Popen(command, cwd=root, stdin=subprocess.DEVNULL, stdout=handle, stderr=subprocess.STDOUT, env=env, start_new_session=True)
        try:
            return process.wait(timeout=TEST_TIMEOUT)
        except subprocess.TimeoutExpired:
            stop_group(process)
            handle.write(f"\ntimed out after {TEST_TIMEOUT} s\n")
            return None


def android_test_name(test):
    test_class, _, method = test.partition("#")
    return f"{method}({test_class})"


def capture_android(root, test, out, label, env):
    raw = out / f"{label}-raw.webm"
    recording = Recording()
    adb = ["adb", "-s", env["ANDROID_SERIAL"]]
    subprocess.run([*adb, "logcat", "-c"], env=env, check=False)
    logcat = subprocess.Popen([*adb, "logcat", "-v", "brief", "TestRunner:I", "*:S"], stdout=subprocess.PIPE, stderr=subprocess.DEVNULL, text=True, env=env)
    name = android_test_name(test)

    def on_logcat(line):
        if name not in line:
            return
        if "started:" in line:
            recording.begin([*adb, "emu", "screenrecord", "start", "--time-limit", "180", "--bit-rate", "6000000", str(raw)], env)
        elif "finished:" in line:
            recording.end()

    reader = threading.Thread(target=stream, args=(logcat, out / f"{label}-logcat.log", on_logcat), daemon=True)
    reader.start()
    command = [str(root / "scripts/android-e2e-test.sh"), f"-Pandroid.testInstrumentationRunnerArguments.class={test}", ANDROID_STEP_SCREENSHOTS]
    code = run_test(command, root, out / f"{label}-e2e.log", env)
    subprocess.run([*adb, "emu", "screenrecord", "stop"], env=env, check=False)
    time.sleep(3)
    logcat.terminate()
    if recording.process is None:
        return code, None, [], {}
    recording.process.wait(timeout=30)
    video, stills = finish_media(raw, out, label, recording.duration())
    stills, captions = use_step_shots(stills, allure_step_shots(root / ".allure/android/results", out, label))
    if captions:
        trim_to_app(video, stills)
    return code, video, stills, captions


def capture_ios(root, test, out, label, env):
    udid = env["SIMULATOR_UDID"]
    raw = out / f"{label}-raw.mov"
    recording = Recording()
    process = subprocess.Popen(
        [str(root / "scripts/ios-e2e.sh"), f"-only-testing:{test}"],
        cwd=root,
        stdin=subprocess.DEVNULL,
        stdout=subprocess.PIPE,
        stderr=subprocess.STDOUT,
        text=True,
        env=dict(env, **IOS_STEP_SCREENSHOTS),
        start_new_session=True,
    )

    def on_output(line):
        if IOS_STARTED.search(line):
            recording.begin(["xcrun", "simctl", "io", udid, "recordVideo", "--codec", "h264", "--force", str(raw)], env)
        elif IOS_FINISHED.search(line):
            recording.end()

    watchdog = threading.Timer(TEST_TIMEOUT, stop_group, args=(process,))
    watchdog.start()
    stream(process, out / f"{label}-e2e.log", on_output)
    code = process.wait()
    watchdog.cancel()
    if recording.process is None:
        return code, None, [], {}
    recording.process.send_signal(signal.SIGINT)
    recording.process.wait(timeout=30)
    video, stills = finish_media(raw, out, label, recording.duration())
    exported = export_xcresult(root / ".allure/ios/results/e2e.xcresult", env)
    try:
        stills, captions = use_step_shots(stills, xcresult_step_shots(exported, out, label))
        if captions:
            trim_to_app(video, stills)
    finally:
        shutil.rmtree(exported, ignore_errors=True)
    return code, video, stills, captions


def main(argv=None):
    parser = argparse.ArgumentParser(description="Record one E2E test on a running device and print the media as JSON.")
    parser.add_argument("platform", choices=("android", "ios"))
    parser.add_argument("--test", required=True)
    parser.add_argument("--out", required=True)
    parser.add_argument("--label", required=True)
    parser.add_argument("--root", required=True)
    arguments = parser.parse_args(argv)
    variable = "ANDROID_SERIAL" if arguments.platform == "android" else "SIMULATOR_UDID"
    if not os.environ.get(variable):
        print(json.dumps({"status": "env-error", "message": f"{variable} is not set: the device did not start"}))
        return 3
    handler = capture_android if arguments.platform == "android" else capture_ios
    code, video, stills, captions = handler(Path(arguments.root).resolve(), arguments.test, Path(arguments.out).resolve(), arguments.label, dict(os.environ))
    print(json.dumps({
        "testExitCode": code,
        "video": video.name if video else None,
        "stills": [still.name for still in stills],
        "captions": captions,
    }))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
