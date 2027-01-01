import importlib.util
import json
from pathlib import Path
import re
import subprocess
import sys
import tempfile
import unittest


_ROOT = Path(__file__).resolve().parents[2]
_SCRIPT = _ROOT / "scripts/ci/changes.py"
_SPEC = importlib.util.spec_from_file_location("changes", _SCRIPT)
changes = importlib.util.module_from_spec(_SPEC)
_SPEC.loader.exec_module(changes)
_WORKFLOW = _ROOT / ".github/workflows/ci.yml"
_GIT = ["git", "-c", "user.name=t", "-c", "user.email=t@example.com", "-c", "commit.gpgsign=false", "-c", "core.hooksPath=/dev/null"]
_ALL = {
    "detekt", "lint", "unit-tests-and-coverage", "ios-unit-tests", "scripts", "desktop-e2e", "android-e2e", "ios-e2e",
}
_GRADLE = _ALL - {"scripts"}


class ChangesTest(unittest.TestCase):
    def test_a_changed_file_needs_only_the_jobs_that_use_it(self):
        cases = [
            ("README.md", set()),
            ("core/db/README.md", set()),
            ("docs/decisions/0001-x.md", set()),
            (".github/ISSUE_TEMPLATE/fix.md", set()),
            (".github/workflows/release.yml", set()),
            ("AGENTS.md", {"scripts"}),
            (".claude/skills/x/SKILL.md", {"scripts"}),
            (".agent-kit/config.json", {"scripts"}),
            ("scripts/versioning/versioning.py", {"scripts"}),
            ("scripts/desktop-e2e.sh", {"scripts", "desktop-e2e"}),
            ("scripts/android-emulator.sh", {"scripts", "android-e2e"}),
            ("core/ui-test/camera/scripts/camera-relay.sh", {"scripts", "android-e2e"}),
            ("scripts/ios-run.sh", {"scripts", "ios-e2e"}),
            ("scripts/device-lock.sh", {"scripts", "desktop-e2e", "android-e2e", "ios-e2e"}),
            (".run/iphoneApp.run.xml", {"desktop-e2e", "ios-e2e"}),
            ("config/detekt/detekt.yml", {"detekt"}),
            ("config/lint/lint.xml", {"lint"}),
            ("iosApp/iosApp/ContentView.swift", {"ios-e2e"}),
            ("androidApp/src/main/AndroidManifest.xml", {"detekt", "lint", "unit-tests-and-coverage", "android-e2e"}),
            ("desktopApp/src/main/kotlin/main.kt", {"detekt", "unit-tests-and-coverage", "desktop-e2e"}),
            ("core/a/src/androidMain/kotlin/A.kt", {"detekt", "lint", "unit-tests-and-coverage", "android-e2e"}),
            ("core/a/src/jvmMain/kotlin/A.kt", {"detekt", "lint", "unit-tests-and-coverage", "desktop-e2e"}),
            ("core/a/src/jvmTest/kotlin/A.kt", {"detekt", "lint", "unit-tests-and-coverage"}),
            ("core/a/src/iosMain/kotlin/A.kt", {"detekt", "ios-unit-tests", "ios-e2e"}),
            ("core/a/src/iosTest/kotlin/A.kt", {"detekt", "ios-unit-tests"}),
            ("feature/a/b/src/uiTest/kotlin/A.kt", {"detekt", "lint", "unit-tests-and-coverage", "ios-unit-tests"}),
            ("shared/src/commonTest/kotlin/A.kt", {"detekt", "lint", "unit-tests-and-coverage", "ios-unit-tests"}),
            ("shared/src/commonMain/kotlin/A.kt", _GRADLE),
            ("core/a/src/sharedByTwoTargetsMain/kotlin/A.kt", _GRADLE),
            ("feature/a/build.gradle.kts", _GRADLE),
            ("gradle/libs.versions.toml", _GRADLE),
            ("gradle.properties", _GRADLE),
            (".github/workflows/ci.yml", _ALL),
            (".github/actions/record-pass/action.yml", _ALL),
            ("scripts/ci/changes.py", _ALL),
            ("unknown.txt", _ALL),
        ]
        for name, want in cases:
            with self.subTest(name):
                self.assertEqual(want, set(changes.jobs_for(name)))

    def test_the_script_prints_the_jobs_of_all_changed_files(self):
        cases = [
            ("doc", {"docs/a.md": "new"}, [], set()),
            ("doc and script", {"docs/a.md": "new", "scripts/x.py": "new"}, [], {"scripts"}),
            ("name that git quotes", {"docs/é two.md": "new"}, [], set()),
            ("deleted code", {}, ["iosApp/App.swift"], {"ios-e2e"}),
            ("code moved to the docs", {"docs/App.swift": "let app = 1\n"}, ["iosApp/App.swift"], {"ios-e2e"}),
            ("no change", {}, [], _ALL),
        ]
        for name, written, deleted, want in cases:
            with self.subTest(name), tempfile.TemporaryDirectory() as directory:
                root = Path(directory)
                (root / "iosApp").mkdir()
                (root / "iosApp/App.swift").write_text("let app = 1\n", encoding="utf-8")
                subprocess.run([*_GIT, "init", "-q"], cwd=root, check=True)
                subprocess.run([*_GIT, "add", "-A"], cwd=root, check=True)
                subprocess.run([*_GIT, "commit", "-qm", "base"], cwd=root, check=True)
                for path, text in written.items():
                    (root / path).parent.mkdir(parents=True, exist_ok=True)
                    (root / path).write_text(text, encoding="utf-8")
                for path in deleted:
                    (root / path).unlink()
                subprocess.run([*_GIT, "add", "-A"], cwd=root, check=True)
                subprocess.run([*_GIT, "commit", "-qm", "change", "--allow-empty"], cwd=root, check=True)

                result = subprocess.run(
                    [sys.executable, str(_SCRIPT), "--repo", directory, "--base", "HEAD^1"], capture_output=True, text=True
                )

                self.assertEqual(0, result.returncode, result.stderr)
                outputs = dict(line.split("=", 1) for line in result.stdout.splitlines())
                outputs.pop("keys")
                self.assertEqual({job: "true" if job in want else "false" for job in _ALL}, outputs, result.stderr)

    def test_a_later_push_reuses_a_pass_only_while_the_files_of_the_job_stay_the_same(self):
        cases = [
            ("no file", {}, [], set()),
            ("doc", {"docs/a.md": "new"}, [], set()),
            ("iOS app", {"iosApp/App.swift": "let app = 2\n"}, [], {"ios-e2e"}),
            ("deleted iOS file", {}, ["iosApp/Extra.swift"], {"ios-e2e"}),
            ("script", {"scripts/x.py": "new"}, [], {"scripts"}),
            ("common code", {"shared/src/commonMain/A.kt": "val a = 2\n"}, [], _GRADLE),
            ("CI workflow", {".github/workflows/ci.yml": "new"}, [], _ALL),
            ("unknown file", {"unknown.txt": "new"}, [], _ALL),
        ]
        for name, written, deleted, want in cases:
            with self.subTest(name), tempfile.TemporaryDirectory() as directory:
                root = Path(directory) / "repo"
                (root / "iosApp").mkdir(parents=True)
                (root / "shared/src/commonMain").mkdir(parents=True)
                subprocess.run([*_GIT, "init", "-q"], cwd=root, check=True)
                subprocess.run([*_GIT, "commit", "-qm", "base", "--allow-empty"], cwd=root, check=True)
                subprocess.run([*_GIT, "tag", "base"], cwd=root, check=True)
                (root / "iosApp/App.swift").write_text("let app = 1\n", encoding="utf-8")
                (root / "iosApp/Extra.swift").write_text("let extra = 1\n", encoding="utf-8")
                (root / "shared/src/commonMain/A.kt").write_text("val a = 1\n", encoding="utf-8")
                (root / "AGENTS.md").write_text("guide\n", encoding="utf-8")
                subprocess.run([*_GIT, "add", "-A"], cwd=root, check=True)
                subprocess.run([*_GIT, "commit", "-qm", "first push"], cwd=root, check=True)
                command = [sys.executable, str(_SCRIPT), "--repo", str(root), "--base", "base"]
                first = subprocess.run(command, check=True, capture_output=True, text=True).stdout
                keys = json.loads(dict(line.split("=", 1) for line in first.splitlines())["keys"])
                passed = Path(directory) / "passed.txt"
                passed.write_text("".join(f"passed-{job}-{key}\n" for job, key in keys.items()), encoding="utf-8")
                for path, text in written.items():
                    (root / path).parent.mkdir(parents=True, exist_ok=True)
                    (root / path).write_text(text, encoding="utf-8")
                for path in deleted:
                    (root / path).unlink()
                subprocess.run([*_GIT, "add", "-A"], cwd=root, check=True)
                subprocess.run([*_GIT, "commit", "-qm", "later push", "--allow-empty"], cwd=root, check=True)

                result = subprocess.run([*command, "--passed", str(passed)], capture_output=True, text=True)

                self.assertEqual(0, result.returncode, result.stderr)
                outputs = dict(line.split("=", 1) for line in result.stdout.splitlines())
                outputs.pop("keys")
                self.assertEqual({job: "true" if job in want else "false" for job in _ALL}, outputs, result.stderr)

    def test_a_pass_counts_only_for_its_own_job(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory) / "repo"
            root.mkdir()
            subprocess.run([*_GIT, "init", "-q"], cwd=root, check=True)
            subprocess.run([*_GIT, "commit", "-qm", "base", "--allow-empty"], cwd=root, check=True)
            (root / "gradle.properties").write_text("a=1\n", encoding="utf-8")
            subprocess.run([*_GIT, "add", "-A"], cwd=root, check=True)
            subprocess.run([*_GIT, "commit", "-qm", "push"], cwd=root, check=True)
            command = [sys.executable, str(_SCRIPT), "--repo", str(root), "--base", "HEAD^1"]
            first = subprocess.run(command, check=True, capture_output=True, text=True).stdout
            keys = json.loads(dict(line.split("=", 1) for line in first.splitlines())["keys"])
            passed = Path(directory) / "passed.txt"
            passed.write_text(f"passed-detekt-{keys['detekt']}\n", encoding="utf-8")

            result = subprocess.run([*command, "--passed", str(passed)], capture_output=True, text=True)

            self.assertEqual(0, result.returncode, result.stderr)
            self.assertIn("detekt=false", result.stdout.splitlines())
            self.assertIn("lint=true", result.stdout.splitlines())

    def test_an_unknown_base_fails_and_prints_no_jobs(self):
        with tempfile.TemporaryDirectory() as directory:
            subprocess.run([*_GIT, "init", "-q"], cwd=directory, check=True)

            result = subprocess.run(
                [sys.executable, str(_SCRIPT), "--repo", directory, "--base", "HEAD^1"], capture_output=True, text=True
            )

            self.assertNotEqual(0, result.returncode)
            self.assertEqual("", result.stdout)

    def test_each_file_that_a_script_test_reads_needs_the_scripts_job(self):
        read = {"AGENTS.md", ".gitignore", ".claude/settings.json"}
        read.update(json.loads((_ROOT / ".agent-kit/manifest.json").read_text(encoding="utf-8"))["files"])
        for path in (_ROOT / "scripts/tests").glob("test_*.py"):
            read.update(re.findall(r'(?:_ROOT|parents\[2\]) / "([^"]+)"', path.read_text(encoding="utf-8")))
        listed = subprocess.run(["git", "ls-files", "-z", "--", *read], cwd=_ROOT, check=True, capture_output=True, text=True)
        names = [name for name in listed.stdout.split("\0") if name]

        self.assertTrue(names)
        for name in names:
            with self.subTest(name):
                self.assertIn("scripts", changes.jobs_for(name))

    def test_each_ci_job_is_skipped_only_when_the_script_says_so(self):
        text = _WORKFLOW.read_text(encoding="utf-8").split("\njobs:\n")[1]
        parts = re.split(r"(?m)^  ([a-z0-9-]+):\n", text)[1:]
        jobs = dict(zip(parts[::2], parts[1::2]))
        find = jobs.pop("changes")

        self.assertEqual(set(changes.JOBS), set(jobs))
        for name, job in jobs.items():
            with self.subTest(name):
                self.assertIn(f"      {name}: ${{{{ steps.changes.outputs.{name} }}}}\n", find)
                self.assertTrue(
                    job.startswith(
                        f"    needs: changes\n    if: ${{{{ !cancelled() && needs.changes.outputs.{name} != 'false' }}}}\n"
                    )
                )

                self.assertEqual(
                    "uses: ./.github/actions/record-pass\n        with:\n          keys: ${{ needs.changes.outputs.keys }}",
                    job.rstrip().split("\n      - ")[-1],
                )

    def test_passes_are_reused_only_in_the_first_attempt_on_a_pull_request_of_this_repository(self):
        text = _WORKFLOW.read_text(encoding="utf-8")

        self.assertIn(
            "      - name: List the jobs that an earlier run passed\n"
            "        if: github.event_name == 'pull_request'"
            " && github.event.pull_request.head.repo.full_name == github.repository"
            " && github.run_attempt == '1'\n",
            text,
        )


if __name__ == "__main__":
    unittest.main()
