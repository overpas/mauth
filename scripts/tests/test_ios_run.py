import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest


_ROOT = Path(__file__).resolve().parents[2]
_OLD_IPHONE = "11111111-1111-1111-1111-111111111111"
_NEW_IPHONE = "22222222-2222-2222-2222-222222222222"
_NEWER_IPAD = "33333333-3333-3333-3333-333333333333"
_NEW_IPAD = "44444444-4444-4444-4444-444444444444"
_NEW_DUO = "55555555-5555-5555-5555-555555555555"

_XCRUN = """#!/bin/sh
echo "xcrun $*" >> "$FAKE_STATE/calls.log"
if [ "$*" = "simctl list devices available" ]; then
    cat "$FAKE_STATE/devices"
fi
exit 0
"""

_LOGGER = """#!/bin/sh
echo "$(basename "$0") $*" >> "$FAKE_STATE/calls.log"
exit 0
"""


def _executable(path, content):
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(content, encoding="utf-8")
    path.chmod(0o755)


def _devices(old_iphone_state="Shutdown"):
    return f"""== Devices ==
-- iOS 26.5 --
    iPhone 17 Pro ({_OLD_IPHONE}) ({old_iphone_state})
-- iOS 28.0 --
    iPad Pro 13-inch (M6) ({_NEWER_IPAD}) (Shutdown)
-- iOS 27.2 --
    iPad Air 11-inch (M4) ({_NEW_IPAD}) (Shutdown)
    iPhone 18 Pro ({_NEW_IPHONE}) (Shutdown)
-- iOS 27.2 --
    iPhone Duo ({_NEW_DUO}) (Shutdown)
-- watchOS 27.2 --
    Apple Watch Series 12 (46mm) (66666666-6666-6666-6666-666666666666) (Shutdown)
"""


class _Harness:

    def __init__(self, directory, devices):
        base = Path(directory)
        self.root = base / "repo"
        self.state = base / "state"
        self.bin = base / "bin"
        self.state.mkdir()
        (self.state / "devices").write_text(devices, encoding="utf-8")
        (self.root / "scripts").mkdir(parents=True)
        shutil.copy2(_ROOT / "scripts" / "ios-run.sh", self.root / "scripts")
        _executable(self.bin / "xcrun", _XCRUN)
        for tool in ("xcodebuild", "open"):
            _executable(self.bin / tool, _LOGGER)

    def run(self):
        return subprocess.run(
            ["bash", str(self.root / "scripts/ios-run.sh")],
            env={
                "PATH": f"{self.bin}:/usr/bin:/bin",
                "HOME": os.environ.get("HOME", str(self.root)),
                "FAKE_STATE": str(self.state),
            },
            capture_output=True,
            text=True,
            timeout=60,
        )

    def calls(self):
        log = self.state / "calls.log"
        return log.read_text(encoding="utf-8").splitlines() if log.exists() else []

    def xcodebuild_calls(self):
        return [call for call in self.calls() if call.startswith("xcodebuild")]


class DeviceChoiceTests(unittest.TestCase):

    def test_builds_for_the_first_iphone_of_the_newest_runtime(self):
        with tempfile.TemporaryDirectory() as directory:
            harness = _Harness(directory, _devices())

            completed = harness.run()

            self.assertEqual(0, completed.returncode, completed.stderr)
            self.assertIn(f"-destination platform=iOS Simulator,id={_NEW_IPHONE}", harness.xcodebuild_calls()[0])

    def test_builds_for_a_booted_iphone_before_a_newer_one(self):
        with tempfile.TemporaryDirectory() as directory:
            harness = _Harness(directory, _devices(old_iphone_state="Booted"))

            completed = harness.run()

            self.assertEqual(0, completed.returncode, completed.stderr)
            self.assertIn(f"-destination platform=iOS Simulator,id={_OLD_IPHONE}", harness.xcodebuild_calls()[0])

    def test_fails_without_a_build_when_no_iphone_simulator_exists(self):
        with tempfile.TemporaryDirectory() as directory:
            harness = _Harness(directory, f"== Devices ==\n-- iOS 27.2 --\n    iPad (A16) ({_NEW_IPAD}) (Shutdown) \n")

            completed = harness.run()

            self.assertEqual(1, completed.returncode)
            self.assertIn("Xcode > Settings > Components", completed.stderr)
            self.assertEqual([], harness.xcodebuild_calls())


class LaunchTests(unittest.TestCase):

    def test_installs_and_launches_the_app_on_the_chosen_iphone(self):
        with tempfile.TemporaryDirectory() as directory:
            harness = _Harness(directory, _devices())

            completed = harness.run()

            calls = harness.calls()
            self.assertEqual(0, completed.returncode, completed.stderr)
            self.assertIn(
                f"xcrun simctl install {_NEW_IPHONE} {harness.root}/iosApp/build/Build/Products/Debug-iphonesimulator/mauth.app",
                calls,
            )
            self.assertEqual(
                f"xcrun simctl launch --console --terminate-running-process {_NEW_IPHONE} by.overpas.mauth.mauth",
                calls[-1],
            )


if __name__ == "__main__":
    unittest.main()
