import contextlib
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest


_LINT = Path(__file__).resolve().parents[2] / "scripts/docs-lint.py"


@contextlib.contextmanager
def _repo():
    with tempfile.TemporaryDirectory() as directory:
        root = Path(directory).resolve()
        subprocess.run(["git", "init", "-q", str(root)], check=True)
        source = root / "src/AccountStore.kt"
        source.parent.mkdir()
        source.write_text("class AccountStore\n", encoding="utf-8")
        subprocess.run(["git", "-C", str(root), "add", "."], check=True)
        yield root


def _lint(root, text, staged=False):
    doc = root / "doc.md"
    doc.write_text(text, encoding="utf-8")
    arguments = []
    if staged:
        subprocess.run(["git", "-C", str(root), "add", "doc.md"], check=True)
    else:
        arguments = [str(doc)]
    completed = subprocess.run(
        [sys.executable, str(_LINT), *arguments], cwd=root, capture_output=True, text=True, timeout=60, check=True
    )
    return completed.stdout


class DocsLintTest(unittest.TestCase):
    def test_flags_a_class_name_of_the_code(self):
        with _repo() as root:
            self.assertIn("[code-name] AccountStore", _lint(root, "The `AccountStore` keeps the list.\n"))

    def test_flags_incidental_state(self):
        with _repo() as root:
            output = _lint(root, "The scheduler has four calls and currently uses 2.6.5.\n")
            self.assertIn("[count] four calls", output)
            self.assertIn("[now] currently", output)
            self.assertIn("[version] 2.6.5", output)

    def test_flags_transcript_residue(self):
        with _repo() as root:
            self.assertIn("[transcript] the user objected", _lint(root, "In 2026 the user objected to it.\n"))

    def test_flags_a_rule_without_a_reason(self):
        with _repo() as root:
            self.assertIn("doc.md:1: [no-reason]", _lint(root, "- Never run two emulators.\n"))

    def test_reason_on_a_continuation_line_counts(self):
        with _repo() as root:
            self.assertEqual("", _lint(root, "- Never run two emulators\n  because the RAM is too small.\n"))

    def test_ignores_code_blocks(self):
        with _repo() as root:
            self.assertEqual("", _lint(root, "```\nNever `AccountStore` 1.2.3\n```\n"))

    def test_lints_staged_markdown_without_arguments(self):
        with _repo() as root:
            self.assertIn("doc.md:1: [now] today", _lint(root, "It works today.\n", staged=True))


if __name__ == "__main__":
    unittest.main()
