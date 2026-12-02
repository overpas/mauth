import contextlib
import importlib.util
import io
import json
import os
from pathlib import Path
import subprocess
import tempfile
import unittest


_ROOT = Path(__file__).resolve().parents[2]
_SPEC = importlib.util.spec_from_file_location("impact", _ROOT / "scripts/impact-analysis/impact.py")
impact = importlib.util.module_from_spec(_SPEC)
_SPEC.loader.exec_module(impact)

SETTINGS = impact.load_settings()


def _files(*pairs):
    return [{"level": level, "kind": kind} for level, kind in pairs]


class ScoringTest(unittest.TestCase):
    def test_impact_sums_importance_times_kind(self):
        files = _files(("I", "creation"), ("II", "change"), ("IV", "refactor"))

        total, _, _ = impact.score_impact(SETTINGS, files)

        self.assertAlmostEqual(5 + 3 * 0.6 + 0.1, total)

    def test_levels_start_inclusive_at_from(self):
        t = SETTINGS["thresholds"]["files"]

        self.assertEqual(0, impact.threshold_level(SETTINGS, "files", t["medium"] - 1))
        self.assertEqual(1, impact.threshold_level(SETTINGS, "files", t["medium"]))
        self.assertEqual(1, impact.threshold_level(SETTINGS, "files", t["high"] - 1))
        self.assertEqual(2, impact.threshold_level(SETTINGS, "files", t["high"]))

    def test_security_floor_raises_low_impact_to_medium(self):
        _, level, applied = impact.score_impact(SETTINGS, _files(("I", "change")))

        self.assertEqual((1, True), (level, applied))

    def test_security_floor_ignores_other_kinds_and_levels(self):
        for pair in (("I", "creation"), ("I", "refactor"), ("II", "change")):
            _, level, applied = impact.score_impact(SETTINGS, _files(pair))

            self.assertEqual((0, False), (level, applied))

    def test_security_floor_off(self):
        off = json.loads(json.dumps(SETTINGS))
        off["security_floor"]["enabled"] = False

        _, level, _ = impact.score_impact(off, _files(("I", "change")))

        self.assertEqual(0, level)

    def test_overall_raises_one_step_at_most(self):
        self.assertEqual(0, impact.combine(0, 0, 0))
        self.assertEqual(1, impact.combine(0, 1, 0))
        self.assertEqual(1, impact.combine(0, 2, 2))
        self.assertEqual(2, impact.combine(1, 2, 0))
        self.assertEqual(1, impact.combine(1, 0, 0))
        self.assertEqual(2, impact.combine(2, 0, 0))

    def test_anomaly_count_is_clamped(self):
        wide = json.loads(json.dumps(SETTINGS))
        wide["anomalies"] = {"per_lines": 1000, "min": 2, "max": 8}

        self.assertEqual(5, impact.anomaly_count(SETTINGS, 0))
        self.assertEqual(5, impact.anomaly_count(SETTINGS, 100000))
        self.assertEqual(2, impact.anomaly_count(wide, 10))
        self.assertEqual(3, impact.anomaly_count(wide, 2001))
        self.assertEqual(8, impact.anomaly_count(wide, 50000))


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
    _write(repo, "build.gradle.kts", "")
    _write(repo, "core/a/build.gradle.kts", "")
    _write(repo, "core/b/build.gradle.kts", "")
    _write(repo, "core/c/build.gradle.kts", "")
    _write(repo, "core/c/src/commonMain/C.kt", "val c = 1\n")
    _write(repo, "iosApp/App.xcodeproj/project.pbxproj", _PBXPROJ_BASE)
    _write(repo, "build-logic/convention/build.gradle.kts", "")
    _write(repo, "core/a/src/commonMain/A.kt", "val a = 1\n")
    _write(repo, "docs/guide.md", "one\n")
    _write(repo, "gradle/libs.versions.toml", _CATALOG_BASE)
    _run(repo, "add", "-A")
    _run(repo, "commit", "-q", "-m", "base")
    _write(repo, "core/a/src/commonMain/A.kt", "val a = 2\nval b = 3\n")
    _write(repo, "core/b/src/commonMain/B.kt", "val b = 1\n")
    _write(repo, "core/b/src/commonTest/BTest.kt", "val t = 1\n")
    _write(repo, "docs/guide.md", "one\ntwo\nthree\nfour\nfive\n")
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

    def test_modules_files_and_lines(self):
        data = _collect(self.repo, self.out)
        by_path = {f["path"]: f for f in data["files"]}

        self.assertEqual(["core/a", "core/b", "core/c"], data["changed_modules"])
        self.assertEqual(["core/a", "core/b", "core/c"], data["modules"])
        self.assertTrue(by_path["docs/guide.md"]["doc"])
        self.assertTrue(by_path["core/b/src/commonTest/BTest.kt"]["test"])
        self.assertTrue(by_path["iosApp/GalleryTestHostUITests/GalleryTest.swift"]["test"])
        self.assertEqual("core/b", by_path["core/b/src/commonMain/B.kt"]["group"])
        self.assertEqual("docs", by_path["docs/guide.md"]["group"])
        self.assertEqual("creation", by_path["core/b/src/commonMain/B.kt"]["suggestion"]["kind"])
        self.assertEqual("change", by_path["core/a/src/commonMain/A.kt"]["suggestion"]["kind"])

    def test_deleted_module_is_a_changed_module(self):
        data = _collect(self.repo, self.out)
        by_path = {f["path"]: f for f in data["files"]}

        self.assertIn("core/c", data["changed_modules"])
        self.assertEqual("core/c", by_path["core/c/src/commonMain/C.kt"]["group"])

    def test_runs_from_a_subdirectory(self):
        data = _collect(self.repo, self.out, cwd=self.repo / "core" / "a")

        self.assertEqual(["core/a", "core/b", "core/c"], data["changed_modules"])
        self.assertEqual(4, sum(1 for d in data["dependencies"] if d["counted"]))

    def test_doc_is_out_of_files_and_lines(self):
        data = _collect(self.repo, self.out)

        self.assertEqual(8, data["totals"]["files"])
        self.assertEqual(18, data["totals"]["lines"])

    def test_dependencies(self):
        data = _collect(self.repo, self.out)
        deps = {d["name"]: d for d in data["dependencies"]}

        self.assertEqual(
            ["app.cash.turbine", "com.google.devtools.ksp", "https://github.com/b/b", "io.coil-kt.coil3"],
            sorted(n for n, d in deps.items() if d["counted"]),
        )
        self.assertEqual("plugin", deps["com.google.devtools.ksp"]["kind"])
        self.assertEqual("swift", deps["https://github.com/b/b"]["kind"])
        self.assertFalse(deps["io.coil-kt.coil3:coil-compose"]["counted"])
        self.assertEqual("group already in use", deps["com.squareup.okio:okio-fakefilesystem"]["reason"])
        self.assertFalse(deps["com.squareup.okio:okio-fakefilesystem"]["counted"])
        self.assertEqual("2.0.0 -> 2.1.0", deps["kotlin"]["version"])
        self.assertFalse(deps["kotlin"]["counted"])
        self.assertEqual("io.mockk:mockk", deps["io.mockk:mockk"]["name"])
        self.assertEqual("version", deps["io.mockk:mockk"]["kind"])
        self.assertFalse(deps["io.mockk:mockk"]["counted"])
        self.assertEqual("1.0.0 -> 1.1.0", deps["io.mockk:mockk"]["version"])
        self.assertEqual(4, sum(1 for d in data["dependencies"] if d["counted"]))


class CatalogTest(unittest.TestCase):
    def test_inline_versions_in_string_and_table_forms(self):
        parsed = impact.parse_catalog('[libraries]\na = "g:a:1.0"\nb = { module = "g:b", version = "2.0" }\n[plugins]\np = "id.p:3.0"\n')

        self.assertEqual(("1.0", "2.0"), (parsed["libs"]["g:a"]["version"], parsed["libs"]["g:b"]["version"]))
        self.assertEqual("3.0", parsed["plugins"]["id.p"]["version"])


class SuggestTest(unittest.TestCase):
    def test_guideline_files_suggest_level_two(self):
        for path in (".claude/hooks/guard.py", ".claude/settings.json", ".claude-plugin/marketplace.json", "AGENTS.md"):
            self.assertEqual("II", impact.suggest(path, "M", 0)["level"], path)


def _entry(path, group, added, deleted, level="IV", kind="change", test=False):
    return {
        "path": path, "group": group, "added": added, "deleted": deleted, "status": "M",
        "test": test, "doc": path.endswith(".md"),
        "suggestion": {"level": level, "kind": kind, "label": "x"},
    }


_COLLECTED = {
    "base": "a" * 40,
    "head": "b" * 40,
    "files": [
        _entry("core/low/L.kt", "core/low", 5, 5),
        _entry("core/big/One.kt", "core/big", 10, 0),
        _entry("core/big/Two.kt", "core/big", 30, 0),
        _entry("core/big/TwoTest.kt", "core/big", 3, 0, test=True),
        _entry("core/mid/M.kt", "core/mid", 1, 1),
    ],
    "modules": ["core/big", "core/low", "core/mid"],
    "changed_modules": ["core/big", "core/low", "core/mid"],
    "totals": {"files": 5, "lines": 50},
    "anomaly_count": 5,
    "dependencies": [
        {"name": "g", "version": "1", "kind": "library", "counted": True, "reason": "new group"},
    ],
}

_JUDGED = {
    "title": "Sample",
    "summary": "A sample change.",
    "files": {
        "core/big/One.kt": {"level": "II", "kind": "creation", "label": "new"},
        "core/big/Two.kt": {"level": "I", "kind": "creation", "label": "keys"},
        "core/mid/M.kt": {"level": "III", "kind": "change", "label": "flow"},
    },
    "anomalies": [{"title": "T", "text": "x", "file": "core/big/Two.kt",
                   "snippet": [{"type": "added", "text": "+a</script><!--<script>"}]}],
    "checked": ["a thing"],
    "dependencies": {"g": "Reason"},
}


def _render(directory, judged):
    (directory / "judged.json").write_text(json.dumps(judged))
    out, err = io.StringIO(), io.StringIO()
    with contextlib.redirect_stdout(out), contextlib.redirect_stderr(err):
        code = impact.main(["render", "--dir", str(directory)])
    return code, out.getvalue(), err.getvalue()


class RenderTest(unittest.TestCase):
    def setUp(self):
        self._tmp = tempfile.TemporaryDirectory()
        self.addCleanup(self._tmp.cleanup)
        self.dir = Path(self._tmp.name)
        (self.dir / "collected.json").write_text(json.dumps(_COLLECTED))

    def test_sorts_modules_and_files_by_descending_score(self):
        code, out, _ = _render(self.dir, _JUDGED)
        data = json.loads((self.dir / "data.json").read_text())
        big = data["groups"][0]

        self.assertEqual(0, code)
        self.assertEqual(["core/big", "core/mid", "core/low"], [m["name"] for m in data["groups"]])
        self.assertEqual(["Two.kt", "One.kt", "TwoTest.kt"], [f["path"].split("/")[-1] for f in big["files"]])
        self.assertEqual([5.0, 3.0, 0.6], [f["score"] for f in big["files"]])
        self.assertEqual(json.loads(out)["overall"], data["overall"])

    def test_unjudged_files_use_the_suggestion_and_are_counted(self):
        _render(self.dir, _JUDGED)
        data = json.loads((self.dir / "data.json").read_text())

        self.assertEqual(2, data["unjudged"])

    def test_index_embeds_the_data_and_escapes_script_ends(self):
        _render(self.dir, _JUDGED)
        html = (self.dir / "index.html").read_text()

        self.assertIn('"core/big/Two.kt"', html)
        self.assertNotIn("__IMPACT_DATA__", html)
        self.assertNotIn("+a</script>", html)
        self.assertNotIn("<!--<script>", html)
        self.assertNotIn("http://", html.replace("http://www.w3.org", ""))
        self.assertNotIn("https://", html)

    def test_levels_are_printed(self):
        _, out, _ = _render(self.dir, _JUDGED)

        self.assertEqual({"overall", "blast", "impact", "dependencies"}, set(json.loads(out)))

    def test_unknown_path_is_an_error(self):
        bad = dict(_JUDGED, files={"core/none/X.kt": {"level": "I", "kind": "change"}})

        code, _, err = _render(self.dir, bad)

        self.assertEqual(2, code)
        self.assertIn("core/none/X.kt", err)

    def test_unknown_level_and_kind_are_errors(self):
        for entry in ({"level": "V", "kind": "change"}, {"level": "I", "kind": "rewrite"}):
            code, _, err = _render(self.dir, dict(_JUDGED, files={"core/low/L.kt": entry}))

            self.assertEqual(2, code)
            self.assertIn("unknown", err)

    def test_malformed_judgments_are_errors(self):
        for bad in (
            dict(_JUDGED, files=["core/low/L.kt"]),
            dict(_JUDGED, files={"core/low/L.kt": "II"}),
            dict(_JUDGED, anomalies=[{"title": "t", "snippet": ["+a"]}]),
            dict(_JUDGED, anomalies=[{"title": "t", "text": "x", "snippet": [{"type": "added"}]}]),
            dict(_JUDGED, anomalies=[{"title": "t"}]),
            dict(_JUDGED, checked="a note"),
            dict(_JUDGED, title=7),
            dict(_JUDGED, summary=None),
            dict(_JUDGED, anomalies=[{"title": "t", "text": "x", "file": {"x": 1}}]),
        ):
            code, _, err = _render(self.dir, bad)

            self.assertEqual(2, code)
            self.assertIn("judged.json", err)

    def test_collected_without_a_key_is_an_error_that_names_it(self):
        (self.dir / "collected.json").write_text(json.dumps({"base": "a"}))

        code, _, err = _render(self.dir, _JUDGED)

        self.assertEqual(2, code)
        self.assertIn("collected.json", err)

    def test_too_many_anomalies_is_an_error(self):
        many = dict(_JUDGED, anomalies=[{"title": "t", "text": "x"}] * 6)

        code, _, _ = _render(self.dir, many)

        self.assertEqual(2, code)


if __name__ == "__main__":
    unittest.main()
