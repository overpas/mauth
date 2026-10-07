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
    "shell pm path "*) if [ -n "$ADB_PACKAGE_MISSING" ] && [ ! -e "$FAKE_STATE/installed" ]; then exit 1; fi ;;
    "shell pm clear "*) if [ -n "$ADB_CLEAR_FAILS" ]; then echo Failed; exit 1; fi ;;
    "shell getprop sys.boot_completed") echo 1 ;;
esac
exit 0
"""

_GRADLEW = """#!/bin/sh
echo "$1" >> "$FAKE_STATE/gradle.log"
case "$1" in
    *:installDebug) : > "$FAKE_STATE/installed" ;;
esac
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
        log = state / "gradle.log"
        return completed, log.read_text(encoding="utf-8").splitlines() if log.exists() else []

    def test_runs_the_tests_after_the_device_reboots(self):
        with tempfile.TemporaryDirectory() as directory:
            completed, tasks = self._run(directory, ADB_LATER_BOOT_ID="rebooted", ADB_STATE="device")

            self.assertEqual(0, completed.returncode, completed.stderr)
            self.assertEqual([":androidApp:connectedAndroidTest"], tasks)

    def test_fails_without_the_tests_when_the_device_does_not_boot_in_time(self):
        with tempfile.TemporaryDirectory() as directory:
            completed, tasks = self._run(directory, ADB_STATE="offline", BOOT_TIMEOUT="2")

            self.assertEqual(1, completed.returncode)
            self.assertIn("The device did not finish booting in 2 s", completed.stderr)
            self.assertEqual([], tasks)

    def test_installs_the_app_before_clearing_it_when_the_device_does_not_know_it(self):
        with tempfile.TemporaryDirectory() as directory:
            completed, tasks = self._run(directory, ADB_PACKAGE_MISSING="1", ADB_STATE="device")

            self.assertEqual(0, completed.returncode, completed.stderr)
            self.assertEqual([":androidApp:installDebug", ":androidApp:connectedAndroidTest"], tasks)

    def test_fails_without_the_tests_when_the_app_data_cannot_be_cleared(self):
        with tempfile.TemporaryDirectory() as directory:
            completed, tasks = self._run(directory, ADB_CLEAR_FAILS="1", ADB_STATE="device")

            self.assertEqual(1, completed.returncode)
            self.assertIn("Could not clear the data of by.overpas.mauth", completed.stderr)
            self.assertEqual([], tasks)


if __name__ == "__main__":
    unittest.main()
