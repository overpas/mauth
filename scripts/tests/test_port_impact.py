import contextlib
import importlib.util
import io
import json
import os
from pathlib import Path
import shutil
import subprocess
import tempfile
import unittest


_ROOT = Path(__file__).resolve().parents[2]


def _load(name, path):
    spec = importlib.util.spec_from_file_location(name, _ROOT / path)
    module = importlib.util.module_from_spec(spec)
    spec.loader.exec_module(module)
    return module


impact = _load("impact", "scripts/impact-analysis/impact.py")
dependencies = _load("dependencies", "scripts/agent-kit/dependencies.py")

_CATALOG_BASE = """[versions]
kotlin = "2.0.0"
okio = "3.0.0"

[libraries]
okio = { module = "com.squareup.okio:okio", version.ref = "okio" }
mockk = "io.mockk:mockk:1.0.0"

[plugins]
kotlin-jvm = { id = "org.jetbrains.kotlin.jvm", version.ref = "kotlin" }
"""

_CATALOG_HEAD = """[versions]
kotlin = "2.1.0"
okio = "3.0.0"
coil = "3.0.0"

[libraries]
okio = { module = "com.squareup.okio:okio", version.ref = "okio" }
okio-fake = { module = "com.squareup.okio:okio-fakefilesystem", version.ref = "okio" }
coil = { module = "io.coil-kt.coil3:coil", version.ref = "coil" }
coil-compose = { module = "io.coil-kt.coil3:coil-compose", version.ref = "coil" }
turbine = "app.cash.turbine:turbine:1.0.0"
mockk = "io.mockk:mockk:1.1.0"

[plugins]
kotlin-jvm = { id = "org.jetbrains.kotlin.jvm", version.ref = "kotlin" }
ksp = { id = "com.google.devtools.ksp", version = "1.0.0" }
"""

_PBXPROJ_BASE = 'repositoryURL = "https://github.com/a/a";\n'
_PBXPROJ_HEAD = _PBXPROJ_BASE + 'repositoryURL = "https://github.com/b/b";\n'


def _run(repo, *args):
    subprocess.run(["git", "-C", str(repo), *args], check=True, capture_output=True)


def _write(repo, path, text):
    target = Path(repo) / path
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_text(text)


def _build_repo(repo):
    _run(repo, "init", "-q", "-b", "main")
    _run(repo, "config", "user.email", "t@example.com")
    _run(repo, "config", "user.name", "t")
    (repo / ".agent-kit").mkdir()
    shutil.copy2(_ROOT / ".agent-kit/config.json", repo / ".agent-kit/config.json")
    (repo / "scripts/agent-kit").mkdir(parents=True)
    shutil.copy2(_ROOT / "scripts/agent-kit/dependencies.py", repo / "scripts/agent-kit/dependencies.py")
    _write(repo, "build.gradle.kts", "")
    _write(repo, "core/a/build.gradle.kts", "")
    _write(repo, "core/b/build.gradle.kts", "")
    _write(repo, "core/c/build.gradle.kts", "")
    _write(repo, "core/c/src/commonMain/C.kt", "val c = 1\n")
    _write(repo, "iosApp/App.xcodeproj/project.pbxproj", _PBXPROJ_BASE)
    _write(repo, "build-logic/convention/build.gradle.kts", "")
    _write(repo, "core/a/src/commonMain/A.kt", "val a = 1\n")
    _write(repo, "gradle/libs.versions.toml", _CATALOG_BASE)
    _run(repo, "add", "-A")
    _run(repo, "commit", "-q", "-m", "base")
    _write(repo, "core/a/src/commonMain/A.kt", "val a = 2\nval b = 3\n")
    _write(repo, "core/b/src/commonMain/B.kt", "val b = 1\n")
    _write(repo, "core/b/src/commonTest/BTest.kt", "val t = 1\n")
    _write(repo, "core/lock/src/commonMain/Lock.kt", "val l = 1\n")
    _write(repo, "feature/list/src/commonMain/List.kt", "val l = 1\n")
    _write(repo, "gradle/libs.versions.toml", _CATALOG_HEAD)
    _write(repo, "iosApp/App.xcodeproj/project.pbxproj", _PBXPROJ_HEAD)
    _write(repo, "iosApp/GalleryTestHostUITests/GalleryTest.swift", "let g = 1\n")
    _run(repo, "rm", "-q", "-r", "core/c")
    _run(repo, "add", "-A")
    _run(repo, "commit", "-q", "-m", "head")


def _collect(repo, out, cwd=None):
    previous = os.getcwd()
    os.chdir(cwd or repo)
    try:
        with contextlib.redirect_stdout(io.StringIO()):
            code = impact.main(["collect", "--base", "HEAD~1", "--head", "HEAD", "--out", str(out)])
    finally:
        os.chdir(previous)
    assert code == 0
    return json.loads((out / "collected.json").read_text())


class CollectTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self._tmp.cleanup)
        self.repo = Path(self._tmp.name) / "repo"
        self.repo.mkdir()
        _build_repo(self.repo)
        self.out = Path(self._tmp.name) / "out"

    def test_gradle_modules_without_build_logic_and_mauth_test_paths(self):
        data = _collect(self.repo, self.out)
        by_path = {f["path"]: f for f in data["files"]}

        self.assertEqual(["core/a", "core/b", "core/c"], data["modules"])
        self.assertEqual(["core/a", "core/b", "core/c"], data["changed_modules"])
        self.assertTrue(by_path["core/b/src/commonTest/BTest.kt"]["test"])
        self.assertTrue(by_path["iosApp/GalleryTestHostUITests/GalleryTest.swift"]["test"])

    def test_mauth_areas_suggest_their_levels(self):
        data = _collect(self.repo, self.out)
        by_path = {f["path"]: f["suggestion"] for f in data["files"]}

        self.assertEqual(("I", "security, storage"), (by_path["core/lock/src/commonMain/Lock.kt"]["level"], by_path["core/lock/src/commonMain/Lock.kt"]["label"]))
        self.assertEqual(("II", "build config"), (by_path["gradle/libs.versions.toml"]["level"], by_path["gradle/libs.versions.toml"]["label"]))
        self.assertEqual(("II", "new user-facing"), (by_path["feature/list/src/commonMain/List.kt"]["level"], by_path["feature/list/src/commonMain/List.kt"]["label"]))

    def test_dependencies_come_from_the_port_also_from_a_subdirectory(self):
        data = _collect(self.repo, self.out, cwd=self.repo / "core" / "a")
        deps = {d["name"]: d for d in data["dependencies"]}

        self.assertEqual(
            ["app.cash.turbine", "com.google.devtools.ksp", "https://github.com/b/b", "io.coil-kt.coil3"],
            sorted(n for n, d in deps.items() if d["counted"]),
        )
        self.assertEqual("plugin", deps["com.google.devtools.ksp"]["kind"])
        self.assertEqual("swift", deps["https://github.com/b/b"]["kind"])
        self.assertFalse(deps["io.coil-kt.coil3:coil-compose"]["counted"])
        self.assertEqual("group already in use", deps["com.squareup.okio:okio-fakefilesystem"]["reason"])
        self.assertEqual("2.0.0 -> 2.1.0", deps["kotlin"]["version"])
        self.assertEqual(("version", "1.0.0 -> 1.1.0", False), (deps["io.mockk:mockk"]["kind"], deps["io.mockk:mockk"]["version"], deps["io.mockk:mockk"]["counted"]))


class CatalogTest(unittest.TestCase):
    def test_inline_versions_in_string_and_table_forms(self):
        parsed = dependencies.parse_catalog('[libraries]\na = "g:a:1.0"\nb = { module = "g:b", version = "2.0" }\n[plugins]\np = "id.p:3.0"\n')

        self.assertEqual(("1.0", "2.0"), (parsed["libs"]["g:a"]["version"], parsed["libs"]["g:b"]["version"]))
        self.assertEqual("3.0", parsed["plugins"]["id.p"]["version"])


if __name__ == "__main__":
    unittest.main()
