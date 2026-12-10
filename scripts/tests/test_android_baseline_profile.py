import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest


_ROOT = Path(__file__).resolve().parents[2]

_GRADLEW = """#!/bin/sh
echo "$*" >> "$FAKE_STATE/gradle.log"
"""


def _run(directory, *arguments):
    base = Path(directory)
    root = base / "repo"
    state = base / "state"
    state.mkdir()
    (root / "scripts").mkdir(parents=True)
    for script in ("android-baseline-profile.sh", "android-emulator.sh", "device-lock.sh"):
        shutil.copy2(_ROOT / "scripts" / script, root / "scripts")
    gradlew = root / "gradlew"
    gradlew.write_text(_GRADLEW, encoding="utf-8")
    gradlew.chmod(0o755)
    completed = subprocess.run(
        ["bash", str(root / "scripts/android-baseline-profile.sh"), *arguments],
        env={
            "PATH": "/usr/bin:/bin",
            "HOME": os.environ.get("HOME", str(root)),
            "E2E_DEVICE_LOCK_HELD": "1",
            "ANDROID_SERIAL": "emulator-5554",
            "FAKE_STATE": str(state),
        },
        capture_output=True,
        text=True,
        timeout=60,
    )
    log = state / "gradle.log"
    return completed, log.read_text(encoding="utf-8").splitlines() if log.exists() else []


class AndroidBaselineProfileTests(unittest.TestCase):

    def test_generate_runs_the_profile_generation(self):
        with tempfile.TemporaryDirectory() as directory:
            completed, gradle = _run(directory, "generate")

            self.assertEqual(0, completed.returncode, completed.stderr)
            self.assertEqual([":androidApp:generateBaselineProfile"], gradle)

    def test_benchmark_runs_only_the_macrobenchmarks_on_the_qa_build(self):
        with tempfile.TemporaryDirectory() as directory:
            completed, gradle = _run(directory, "benchmark")

            self.assertEqual(0, completed.returncode, completed.stderr)
            self.assertEqual(1, len(gradle))
            self.assertIn(":androidApp:baseline-profile:connectedBenchmarkQaAndroidTest", gradle[0])
            self.assertIn("androidx.benchmark.enabledRules=macrobenchmark", gradle[0])

    def test_fails_with_usage_and_runs_nothing_for_an_unknown_mode(self):
        with tempfile.TemporaryDirectory() as directory:
            completed, gradle = _run(directory, "other")

            self.assertEqual(2, completed.returncode)
            self.assertIn("Usage:", completed.stderr)
            self.assertEqual([], gradle)

    def test_fails_with_usage_without_a_mode(self):
        with tempfile.TemporaryDirectory() as directory:
            completed, gradle = _run(directory)

            self.assertEqual(2, completed.returncode)
            self.assertEqual([], gradle)


if __name__ == "__main__":
    unittest.main()
