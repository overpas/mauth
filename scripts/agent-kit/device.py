#!/usr/bin/env python3
from __future__ import annotations

import os
import re
import shutil
import subprocess
import sys
import time
from pathlib import Path


ROOT = Path(__file__).resolve().parents[2]
EMULATOR_SCRIPT = ROOT / "scripts/android-emulator.sh"
IOS_DEVICE = os.environ.get("DEVICE", "iPhone 17 Pro")
IOS_VERSION = os.environ.get("OS_VERSION", "26.5")
EMULATOR_START_TIMEOUT = 1800
EMULATOR_STOP_TIMEOUT = 300


def sdk_dir(root=ROOT):
    properties = root / "local.properties"
    if properties.exists():
        for line in properties.read_text(encoding="utf-8").splitlines():
            if line.startswith("sdk.dir="):
                return Path(line[len("sdk.dir="):].strip())
    return None


def tool_path(root=ROOT):
    sdk = sdk_dir(root)
    current = os.environ.get("PATH", "")
    if sdk is None:
        return current
    return os.pathsep.join([str(sdk / "platform-tools"), str(sdk / "emulator"), current])


def tool_env(root=ROOT):
    return dict(os.environ, PATH=tool_path(root))


def quiet(command, env, timeout=120):
    try:
        return subprocess.run(command, capture_output=True, text=True, env=env, timeout=timeout)
    except (OSError, subprocess.TimeoutExpired):
        return None


def adb_serials(env):
    completed = quiet(["adb", "devices"], env)
    if completed is None or completed.returncode != 0:
        return {}
    serials = {}
    for line in completed.stdout.splitlines()[1:]:
        parts = line.split("\t")
        if len(parts) == 2:
            serials[parts[0]] = parts[1]
    return serials


def simulator_udid(env):
    completed = quiet(["xcrun", "simctl", "list", "devices", "available"], env)
    if completed is None or completed.returncode != 0:
        return None
    inside = False
    for line in completed.stdout.splitlines():
        if line.startswith("-- "):
            inside = line == f"-- iOS {IOS_VERSION} --"
        elif inside and line.startswith(f"    {IOS_DEVICE} ("):
            found = re.search(r"\(([0-9A-F-]{36})\)", line)
            if found:
                return found.group(1)
    return None


def kill_emulators(env):
    emulators = [serial for serial in adb_serials(env) if serial.startswith("emulator-")]
    for serial in emulators:
        quiet(["adb", "-s", serial, "emu", "kill"], env)
    deadline = time.monotonic() + 60
    while time.monotonic() < deadline and any(serial in adb_serials(env) for serial in emulators):
        time.sleep(2)


def shutdown_simulators(env):
    if shutil.which("xcrun", path=env.get("PATH")) is not None:
        quiet(["xcrun", "simctl", "shutdown", "all"], env)


def android_preflight(env):
    sdk = sdk_dir()
    if sdk is None or not (sdk / "platform-tools" / "adb").exists():
        return ["adb is missing: set sdk.dir in local.properties to the Android SDK"]
    if not (sdk / "emulator" / "emulator").exists():
        return ["the Android emulator is missing: install it with android sdk install emulator"]
    return []


def android_up(env):
    completed = quiet([str(EMULATOR_SCRIPT), "start"], env, EMULATOR_START_TIMEOUT)
    if completed is None:
        print(f"the e2e emulator did not start in {EMULATOR_START_TIMEOUT} s", file=sys.stderr)
        return 1
    if completed.stderr.strip():
        print(completed.stderr.rstrip(), file=sys.stderr)
    serials = completed.stdout.split()
    if completed.returncode != 0 or not serials:
        reasons = completed.stderr.strip().splitlines() or ["no serial"]
        print(f"the e2e emulator did not start: {reasons[-1]}", file=sys.stderr)
        return 1
    print(f"ANDROID_SERIAL={serials[-1]}")
    print(f"PATH={env['PATH']}")
    return 0


def ios_preflight(env):
    if shutil.which("xcodebuild", path=env.get("PATH")) is None:
        return ["xcodebuild is missing"]
    if simulator_udid(env) is None:
        return [f"no simulator \"{IOS_DEVICE}\" on iOS {IOS_VERSION}: install the runtime or set DEVICE and OS_VERSION"]
    return []


def ios_up(env):
    udid = simulator_udid(env)
    if udid is None:
        print(f"No simulator \"{IOS_DEVICE}\" on iOS {IOS_VERSION}", file=sys.stderr)
        return 1
    quiet(["xcrun", "simctl", "boot", udid], env)
    quiet(["xcrun", "simctl", "bootstatus", udid], env, 600)
    print(f"SIMULATOR_UDID={udid}")
    return 0


def report(problems):
    for problem in problems:
        print(problem)
    return 1 if problems else 0


def android(action, env):
    if action == "preflight":
        return report(android_preflight(env))
    if action == "up":
        return android_up(env)
    if action == "alive":
        return 0 if adb_serials(env).get(os.environ.get("ANDROID_SERIAL", "")) == "device" else 1
    if action == "release":
        quiet([str(EMULATOR_SCRIPT), "stop"], env, EMULATOR_STOP_TIMEOUT)
        return 0
    kill_emulators(env)
    return 0


def ios(action, env):
    if action == "preflight":
        return report(ios_preflight(env))
    if action == "up":
        return ios_up(env)
    if action == "alive":
        return 0
    shutdown_simulators(env)
    return 0


def main(argv=None):
    arguments = sys.argv[1:] if argv is None else argv
    actions = ("preflight", "up", "alive", "release", "clear")
    if len(arguments) != 2 or arguments[0] not in ("android", "ios") or arguments[1] not in actions:
        print(f"usage: device.py <android|ios> <{'|'.join(actions)}>", file=sys.stderr)
        return 2
    handler = android if arguments[0] == "android" else ios
    return handler(arguments[1], tool_env())


if __name__ == "__main__":
    raise SystemExit(main())
