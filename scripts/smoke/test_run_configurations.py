import os
from pathlib import Path
import shlex
import subprocess
import tempfile
import time
import unittest
import xml.etree.ElementTree as ElementTree


_ROOT = Path(__file__).resolve().parents[2]
_ANDROID_APP_ID = "by.overpas.mauth"
_IOS_BUNDLE_ID = "by.overpas.mauth.mauth"
_START_TIMEOUT = 1200
_LAUNCH_TIMEOUT = 60
_ALIVE_SECONDS = 5


def _configurations():
    configurations = {}
    for path in sorted((_ROOT / ".run").glob("*.run.xml")):
        configuration = ElementTree.parse(path).getroot().find("configuration")
        configurations[configuration.get("name")] = configuration
    return configurations


def _expand(value):
    return (value or "").replace("$PROJECT_DIR$", str(_ROOT))


def _option(element, name):
    return _expand(element.find(f"option[@name='{name}']").get("value"))


def _adb():
    sdk = next(
        line.split("=", 1)[1]
        for line in (_ROOT / "local.properties").read_text(encoding="utf-8").splitlines()
        if line.startswith("sdk.dir=")
    )
    return str(Path(sdk) / "platform-tools" / "adb")


def _succeeds(command, env=None):
    return subprocess.run(command, env=env, capture_output=True, text=True).returncode == 0


def _booted_simulators():
    listing = subprocess.run(["xcrun", "simctl", "list", "devices", "booted"], capture_output=True, text=True).stdout
    return {line.split("(")[1].split(")")[0] for line in listing.splitlines() if "(Booted)" in line}


def _ios_app_runs(udid):
    services = subprocess.run(["xcrun", "simctl", "spawn", udid, "launchctl", "list"], capture_output=True, text=True).stdout
    return any(
        len(fields) == 3 and fields[0] != "-" and fields[2].startswith(f"UIKitApplication:{_IOS_BUNDLE_ID}[")
        for fields in (line.split("\t") for line in services.splitlines())
    )


class RunConfigurationTests(unittest.TestCase):

    def setUp(self):
        self.log = Path(tempfile.mkdtemp()) / "run.log"
        self.env = dict(os.environ)

    def test_android_app_starts(self):
        def running():
            return _succeeds([_adb(), "shell", "pidof", _ANDROID_APP_ID], self.env)

        self._assert_starts("androidApp", running)

    def test_desktop_app_starts(self):
        def running():
            return _succeeds(["pgrep", "-f", "by.overpas.mauth.MainKt"])

        self.addCleanup(subprocess.run, ["pkill", "-f", "by.overpas.mauth.MainKt"])
        self._assert_starts("desktopApp", running)

    def test_every_run_configuration_has_a_start_test(self):
        tested = {name[len("test_"):-len("_app_starts")] + "App" for name in dir(self) if name.endswith("_app_starts")}

        self.assertEqual(tested, set(_configurations()))

    def test_iphone_app_starts(self):
        booted_before = _booted_simulators()

        def running():
            return any(_ios_app_runs(udid) for udid in _booted_simulators())

        def stop():
            for udid in _booted_simulators():
                subprocess.run(["xcrun", "simctl", "terminate", udid, _IOS_BUNDLE_ID], capture_output=True)
                if udid not in booted_before:
                    subprocess.run(["xcrun", "simctl", "shutdown", udid], capture_output=True)

        self.addCleanup(stop)
        self._assert_starts("iphoneApp", running)

    def _assert_starts(self, name, running):
        configuration = _configurations()[name]
        self.assertFalse(running(), f"{name} already runs; stop it before the test")

        process = self._start(configuration)

        timeout = _LAUNCH_TIMEOUT if process is None else _START_TIMEOUT
        deadline = time.monotonic() + timeout
        while not running():
            if process is not None and process.poll() is not None:
                self.fail(f"{name} stopped with code {process.returncode} before the app started:\n{self._log_tail()}")
            if time.monotonic() > deadline:
                self.fail(f"{name} did not start the app in {timeout} s:\n{self._log_tail()}")
            time.sleep(1)
        time.sleep(_ALIVE_SECONDS)
        self.assertTrue(running(), f"{name} started the app, but the app stopped:\n{self._log_tail()}")

    def _start(self, configuration):
        launchers = {
            "AndroidRunConfigurationType": self._start_android,
            "GradleRunConfiguration": self._start_gradle,
            "ShConfigurationType": self._start_shell,
        }
        return launchers[configuration.get("type")](configuration)

    def _start_shell(self, configuration):
        command = [
            _option(configuration, "INTERPRETER_PATH"),
            *shlex.split(_option(configuration, "INTERPRETER_OPTIONS")),
            _option(configuration, "SCRIPT_PATH"),
            *shlex.split(_option(configuration, "SCRIPT_OPTIONS")),
        ]
        return self._popen(command, _option(configuration, "SCRIPT_WORKING_DIRECTORY"))

    def _start_gradle(self, configuration):
        settings = configuration.find("ExternalSystemSettings")
        tasks = [task.get("value") for task in settings.findall("option[@name='taskNames']/list/option")]
        project = _option(settings, "externalProjectPath")
        command = [str(_ROOT / "gradlew"), "-p", project, *tasks, *shlex.split(_option(settings, "scriptParameters"))]
        return self._popen(command, project)

    def _start_android(self, configuration):
        self.assertEqual("default_activity", _option(configuration, "MODE"))
        emulator = str(_ROOT / "scripts" / "android-emulator.sh")
        started = subprocess.run([emulator, "start"], capture_output=True, text=True)
        self.addCleanup(subprocess.run, [emulator, "stop"], capture_output=True)
        self.assertEqual(0, started.returncode, started.stderr)
        self.env["ANDROID_SERIAL"] = started.stdout.strip().splitlines()[-1]
        self._run([_adb(), "uninstall", _ANDROID_APP_ID])
        module = configuration.find("module").get("name").split(".", 1)[1]
        installed = self._run([str(_ROOT / "gradlew"), "-p", str(_ROOT), f":{module.replace('.', ':')}:installDebug"])
        self.assertEqual(0, installed.returncode, self._log_tail())
        launched = self._run([_adb(), "shell", "monkey", "-p", _ANDROID_APP_ID, "-c", "android.intent.category.LAUNCHER", "1"])
        self.assertEqual(0, launched.returncode, self._log_tail())
        return None

    def _popen(self, command, directory):
        output = self.log.open("a", encoding="utf-8")
        self.addCleanup(output.close)
        process = subprocess.Popen(command, cwd=directory, env=self.env, stdout=output, stderr=subprocess.STDOUT, start_new_session=True)
        self.addCleanup(self._stop, process)
        return process

    def _run(self, command):
        with self.log.open("a", encoding="utf-8") as output:
            return subprocess.run(command, cwd=_ROOT, env=self.env, stdout=output, stderr=subprocess.STDOUT)

    def _stop(self, process):
        if process.poll() is None:
            os.killpg(process.pid, 15)
            try:
                process.wait(timeout=60)
            except subprocess.TimeoutExpired:
                os.killpg(process.pid, 9)
                process.wait()

    def _log_tail(self):
        return "\n".join(self.log.read_text(encoding="utf-8").splitlines()[-40:]) if self.log.exists() else ""


if __name__ == "__main__":
    unittest.main()
