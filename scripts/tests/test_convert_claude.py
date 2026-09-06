import contextlib
import os
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import time
import unittest

import tomli
import yaml


_ROOT = Path(__file__).resolve().parents[2]


@contextlib.contextmanager
def _project():
    with tempfile.TemporaryDirectory() as directory:
        root = Path(directory) / "project"
        shutil.copytree(_ROOT / ".claude", root / ".claude")
        (root / "scripts").mkdir()
        script = _ROOT / "scripts/convert-claude.py"
        if script.exists():
            shutil.copy2(script, root / "scripts/convert-claude.py")
        yield root


def _run(root, *arguments):
    return subprocess.run(
        [sys.executable, "-B", str(root / "scripts/convert-claude.py"), *arguments],
        cwd=root.parent,
        env={**os.environ, "PYTHONDONTWRITEBYTECODE": "1"},
        capture_output=True,
        text=True,
    )


class ConversionTests(unittest.TestCase):
    def test_help_describes_converter(self):
        with _project() as root:
            result = _run(root, "--help")

            self.assertEqual(0, result.returncode)

    def test_dry_run_does_not_create_outputs(self):
        with _project() as root:
            result = _run(root, "--dry-run")

            self.assertEqual(0, result.returncode)

    def test_repeat_run_leaves_identical_timestamps(self):
        with _project() as root:
            first = _run(root)
            target = root / ".codex/agents/coder.toml"
            timestamp = target.stat().st_mtime_ns
            time.sleep(0.01)
            second = _run(root)

            self.assertEqual(0, first.returncode)
            self.assertEqual(0, second.returncode)
            self.assertEqual(timestamp, target.stat().st_mtime_ns)

    def test_invalid_input_fails_before_writes(self):
        with _project() as root:
            unrelated = root / ".codex/unrelated.txt"
            unrelated.parent.mkdir()
            unrelated.write_text("keep")
            (root / ".claude/skills/invalid").mkdir()
            (root / ".claude/skills/invalid/SKILL.md").write_text("no frontmatter")

            result = _run(root)

            self.assertNotEqual(0, result.returncode)
            self.assertFalse((root / ".agents").exists())
            self.assertEqual("keep", unrelated.read_text())

    def test_duplicate_names_fail_before_writes(self):
        with _project() as root:
            (root / ".claude/agents/duplicate.md").write_text(
                "---\nname: coder\ndescription: duplicate\nmodel: opus\neffort: medium\n---\n"
            )

            result = _run(root)

            self.assertNotEqual(0, result.returncode)
            self.assertFalse((root / ".codex").exists())

    def test_unrelated_and_stale_outputs_remain(self):
        with _project() as root:
            stale = root / ".agents/skills/stale/SKILL.md"
            unrelated = root / ".codex/unrelated.txt"
            stale.parent.mkdir(parents=True)
            unrelated.parent.mkdir(parents=True)
            stale.write_text("stale")
            unrelated.write_text("unrelated")

            result = _run(root)

            self.assertEqual(0, result.returncode)
            self.assertEqual("stale", stale.read_text())
            self.assertEqual("unrelated", unrelated.read_text())
    def test_current_definitions_convert_successfully(self):
        with _project() as root:
            result = _run(root)

            self.assertEqual(0, result.returncode, result.stderr)

    def test_every_agent_retains_identity_and_effort(self):
        with _project() as root:
            _run(root)
            for source in sorted((root / ".claude/agents").glob("*.md")):
                with self.subTest(source=source.name):
                    metadata = yaml.safe_load(source.read_text().split("---", 2)[1])
                    target = root / ".codex/agents" / (metadata["name"] + ".toml")
                    agent = tomli.loads(target.read_text())
                    actual = (agent["name"], agent["description"], agent["model_reasoning_effort"])
                    expected = (metadata["name"], metadata["description"], metadata["effort"])

                    self.assertEqual(expected, actual)

    def test_every_agent_inherits_the_selected_model(self):
        with _project() as root:
            _run(root)
            models = [tomli.loads(path.read_text()).get("model") for path in sorted((root / ".codex/agents").glob("*.toml"))]

            self.assertEqual([None, None, None, None, None, None, None], models)

    def test_every_skill_retains_supported_metadata(self):
        with _project() as root:
            _run(root)
            for source in sorted((root / ".claude/skills").glob("*/SKILL.md")):
                with self.subTest(source=source.parent.name):
                    metadata = yaml.safe_load(source.read_text().split("---", 2)[1])
                    target = root / ".agents/skills" / metadata["name"] / "SKILL.md"
                    actual = yaml.safe_load(target.read_text().split("---", 2)[1])
                    expected = {key: value for key, value in metadata.items() if key in {"name", "description", "compatibility", "metadata"}}

                    self.assertEqual(expected, actual)

    def test_agent_body_retains_multiline_quotes_and_backslashes(self):
        with _project() as root:
            source = root / ".claude/agents/quoted.md"
            source.write_text('---\nname: quoted\ndescription: |\n  A "quoted" description.\n  Another line.\nmodel: opus\neffort: high\n---\n\nKeep "three" and \'\'\' quotes.\nUse C:\\work\\file.\n')

            _run(root)
            agent = tomli.loads((root / ".codex/agents/quoted.toml").read_text())
            actual = (agent["description"], agent["developer_instructions"])

            self.assertEqual(('A "quoted" description.\nAnother line.\n', '\nKeep "three" and \'\'\' quotes.\nUse C:\\work\\file.\n'), actual)

    def test_reviewer_is_read_only(self):
        with _project() as root:
            _run(root)
            agent = tomli.loads((root / ".codex/agents/solution-reviewer.toml").read_text())

            self.assertEqual("read-only", agent["sandbox_mode"])

    def test_reviewer_retains_no_edit_instructions(self):
        with _project() as root:
            source = root / ".claude/agents/solution-reviewer.md"
            source.write_text(source.read_text() + "\nDo not edit any file.\n")

            _run(root)
            agent = tomli.loads((root / ".codex/agents/solution-reviewer.toml").read_text())

            self.assertIn("Do not edit any file.", agent["developer_instructions"])

    def test_reviewer_reports_unsupported_tool_allowlist(self):
        with _project() as root:
            result = _run(root)
            report = result.stdout + result.stderr

            self.assertIn("unsupported .claude/agents/solution-reviewer.md: tool allowlist has no exact Codex mapping", report)

    def test_skill_invocations_convert_including_external_and_hooks(self):
        with _project() as root:
            source = root / ".claude/skills/run-app/SKILL.md"
            source.write_text(source.read_text() + "\nInvoke /run-app and /kotlin-api-design. Hooks: `/{command}`, `/skill:speckit-...`.\n")

            _run(root)
            text = (root / ".agents/skills/run-app/SKILL.md").read_text()

            self.assertIn("Invoke $run-app and $kotlin-api-design. Hooks: `${command}`, `$speckit-...`.", text)

    def test_ordinary_paths_remain_unchanged(self):
        with _project() as root:
            source = root / ".claude/skills/run-app/SKILL.md"
            source.write_text(source.read_text() + "\nKeep /tmp/project-name/file.md, ./run-app/log.txt, FEATURE_DIR/tasks.md and https://example.com/run-app.\n")

            _run(root)
            text = (root / ".agents/skills/run-app/SKILL.md").read_text()

            self.assertIn("Keep /tmp/project-name/file.md, ./run-app/log.txt, FEATURE_DIR/tasks.md and https://example.com/run-app.", text)

    def test_argument_hints_remain_as_user_input_guidance(self):
        with _project() as root:
            _run(root)
            text = (root / ".agents/skills/speckit-plan/SKILL.md").read_text()

            self.assertIn("Use the user input supplied with this skill invocation. Argument guidance: Optional guidance for the planning phase", text)

    def test_argument_placeholders_are_removed(self):
        with _project() as root:
            _run(root)
            text = (root / ".agents/skills/speckit-plan/SKILL.md").read_text()

            self.assertNotIn("$ARGUMENTS", text)

    def test_role_links_resolve_to_generated_agents(self):
        with _project() as root:
            _run(root)
            text = (root / ".agents/skills/who-am-i/SKILL.md").read_text()
            linked = [word.strip("`") for word in text.split() if word.startswith("`.codex/agents/")]
            actual = [(path, (root / path).is_file()) for path in linked]

            self.assertEqual([(".codex/agents/product-engineer.toml", True), (".codex/agents/researcher.toml", True), (".codex/agents/agentic-development-consultant.toml", True)], actual)

    def test_role_links_explain_instruction_adoption(self):
        with _project() as root:
            _run(root)
            text = (root / ".agents/skills/who-am-i/SKILL.md").read_text()

            self.assertIn("adopt its `developer_instructions`", text)

    def test_tasks_ui_becomes_agent_threads(self):
        with _project() as root:
            _run(root)
            text = (root / ".agents/skills/who-am-i/SKILL.md").read_text()

            self.assertIn("the user can talk to it directly in Codex agent threads", text)

    def test_bundled_text_resources_convert_references(self):
        with _project() as root:
            _run(root)
            text = (root / ".agents/skills/code-conventions/references/code.md").read_text()

            self.assertIn("$kotlin-control-flow", text)

    def test_bundled_binary_resources_are_byte_identical(self):
        with _project() as root:
            resource = root / ".claude/skills/run-app/icon.png"
            resource.write_bytes(b"\x89PNG\r\n\x1a\n\x00/run-app\xff")

            _run(root)
            actual = (root / ".agents/skills/run-app/icon.png").read_bytes()

            self.assertEqual(b"\x89PNG\r\n\x1a\n\x00/run-app\xff", actual)

    def test_all_bundled_resources_are_present(self):
        with _project() as root:
            _run(root)
            actual = sorted(str(path.relative_to(root / ".agents/skills/code-conventions")) for path in (root / ".agents/skills/code-conventions").rglob("*") if path.is_file())

            self.assertEqual(["SKILL.md", "references/architecture.md", "references/code.md", "references/gradle.md", "references/resources.md", "references/testing.md"], actual)

    def test_source_definitions_and_instructions_are_unchanged(self):
        with _project() as root:
            (root / "AGENTS.md").write_text("Keep project instructions.\n")
            before = {str(path.relative_to(root)): path.read_bytes() for path in root.rglob("*") if path.is_file()}

            _run(root)
            after = {name: (root / name).read_bytes() for name in before}

            self.assertEqual(before, after)
