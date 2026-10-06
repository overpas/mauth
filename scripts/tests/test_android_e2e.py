import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest


_ROOT = Path(__file__).resolve().parents[2]

_ADB = """#!/bin/sh
case "$*" in
    "shell cat /proc/sys/kernel/random/boot_id")
        if [ -e "$FAKE_STATE/boot-id-read" ]; then
            if [ -n "$ADB_LATER_BOOT_ID" ]; then echo "$ADB_LATER_BOOT_ID"; fi
        else
            : > "$FAKE_STATE/boot-id-read"
            echo "initial"
        fi
        ;;
    "get-state") echo "$ADB_STATE" ;;
    "shell getprop sys.boot_completed") echo 1 ;;
esac
exit 0
"""

_GRADLEW = """#!/bin/sh
: > "$FAKE_STATE/gradle-ran"
exit 0
"""


def _executable(path, content):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(content, encoding="utf-8")
    path.chmod(0o755)


class AndroidE2eScriptTest(unittest.TestCase):

    def _run(self, directory, **env):
        root = Path(directory) / "repo"
        state = Path(directory) / "state"
        state.mkdir()
        (root / "scripts").mkdir(parents=True)
        shutil.copy2(_ROOT / "scripts/android-e2e-test.sh", root / "scripts")
        shutil.copy2(_ROOT / "scripts/device-lock.sh", root / "scripts")
        _executable(root / "gradlew", _GRADLEW)
        bin_dir = Path(directory) / "bin"
        _executable(bin_dir / "adb", _ADB)
        _executable(bin_dir / "allure", "#!/bin/sh\nexit 0\n")
        completed = subprocess.run(
            ["bash", str(root / "scripts/android-e2e-test.sh")],
            env={
                "PATH": f"{bin_dir}:/usr/bin:/bin",
                "HOME": os.environ.get("HOME", directory),
                "E2E_DEVICE_LOCK_HELD": "1",
                "FAKE_STATE": str(state),
                **env,
            },
            capture_output=True,
            text=True,
            timeout=60,
        )
        return completed, (state / "gradle-ran").exists()

    def test_runs_the_tests_after_the_device_reboots(self):
        with tempfile.TemporaryDirectory() as directory:
            completed, gradle_ran = self._run(directory, ADB_LATER_BOOT_ID="rebooted", ADB_STATE="device")

            self.assertEqual(0, completed.returncode, completed.stderr)
            self.assertTrue(gradle_ran)

    def test_fails_without_the_tests_when_the_device_does_not_boot_in_time(self):
        with tempfile.TemporaryDirectory() as directory:
            completed, gradle_ran = self._run(directory, ADB_STATE="offline", BOOT_TIMEOUT="2")

            self.assertEqual(1, completed.returncode)
            self.assertIn("The device did not finish booting in 2 s", completed.stderr)
            self.assertFalse(gradle_ran)


if __name__ == "__main__":
    unittest.main()
