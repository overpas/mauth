#!/usr/bin/env python3
from __future__ import annotations

import argparse
import json
import shutil
import subprocess
from pathlib import Path


ROOT = Path(__file__).resolve().parents[2]


def scan(arguments):
    if shutil.which("gitleaks") is None:
        return ["gitleaks is missing: install it with brew install gitleaks"]
    command = ["gitleaks", "git", "--no-banner", "--redact", "--report-format", "json", "--report-path", "-", "--config", str(ROOT / ".gitleaks.toml")]
    if arguments.staged:
        command += ["--pre-commit", "--staged"]
    else:
        command += ["--ignore-gitleaks-allow", f"--log-opts={arguments.base}..HEAD"]
    completed = subprocess.run([*command, str(ROOT)], cwd=ROOT, capture_output=True, text=True)
    try:
        findings = json.loads(completed.stdout or "[]")
    except json.JSONDecodeError:
        return [f"gitleaks failed: {completed.stderr.strip()[-500:]}"]
    where = "staged" if arguments.staged else "added"
    return [f"secret {where} in {item['File']} ({item['RuleID']}{', commit ' + item['Commit'][:8] if item.get('Commit') else ''})" for item in findings]


def main(argv=None):
    parser = argparse.ArgumentParser(description="Print one line per secret that gitleaks finds.")
    target = parser.add_mutually_exclusive_group(required=True)
    target.add_argument("--base")
    target.add_argument("--staged", action="store_true")
    problems = scan(parser.parse_args(argv))
    for problem in problems:
        print(problem)
    return 1 if problems else 0


if __name__ == "__main__":
    raise SystemExit(main())
