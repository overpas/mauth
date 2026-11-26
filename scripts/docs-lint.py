#!/usr/bin/env python3
from __future__ import annotations

import re
import subprocess
import sys
from pathlib import Path


SOURCE_SUFFIXES = (".kt", ".swift")
REASON = re.compile(r"\b(?:because|so that|since|otherwise|to avoid|or else|which|unless|until)\b|\bso\b|:|—", re.IGNORECASE)
CHECKS = (
    ("version", re.compile(r"\b\d+\.\d+\.\d+\b")),
    ("count", re.compile(
        r"\b(?:two|three|four|five|six|seven|eight|nine|ten|\d+) "
        r"(?:calls|methods|functions|classes|modules|screens|files|fields|properties|parameters|tables|columns)\b",
        re.IGNORECASE,
    )),
    ("now", re.compile(r"\b(?:currently|today|at the moment|for now|right now|as of now)\b", re.IGNORECASE)),
    ("transcript", re.compile(
        r"\bthe user (?:said|asked|wanted|objected|found|told)\b|\bin the [\w -]{1,40} session\b",
        re.IGNORECASE,
    )),
)
RULE = re.compile(r"\b(?:never|always|must|do not|don't)\b", re.IGNORECASE)
BACKTICK = re.compile(r"`([^`\s]+)`")


def git(root, *arguments):
    return subprocess.run(["git", "-C", str(root), *arguments], capture_output=True, text=True, check=True).stdout


def code_names(root):
    return {Path(path).stem for path in git(root, "ls-files").splitlines() if path.endswith(SOURCE_SUFFIXES)}


def items(text):
    item = []
    fenced = False
    for number, line in enumerate(text.splitlines(), 1):
        if line.lstrip().startswith("```"):
            fenced = not fenced
            continue
        if fenced:
            continue
        starts = re.match(r"\s*(?:[-*]|\d+\.)\s", line) or not line.strip() or line.startswith("#")
        if starts and item:
            yield item
            item = []
        if line.strip():
            item.append((number, line))
    if item:
        yield item


def lint(text, names):
    findings = []
    for item in items(text):
        joined = " ".join(line for _, line in item)
        for number, line in item:
            for token in BACKTICK.findall(line):
                if token in names:
                    findings.append((number, "code-name", token))
            for check, pattern in CHECKS:
                for match in pattern.finditer(line):
                    findings.append((number, check, match.group(0)))
        if RULE.search(joined) and not REASON.search(joined) and not item[0][1].startswith("#"):
            findings.append((item[0][0], "no-reason", item[0][1].strip()))
    return sorted(findings)


def staged_markdown(root):
    paths = git(root, "diff", "--cached", "--name-only", "--diff-filter=ACMR").splitlines()
    return [path for path in paths if path.endswith(".md")]


def main(argv):
    root = Path(git(Path.cwd(), "rev-parse", "--show-toplevel").strip())
    paths = argv or staged_markdown(root)
    names = code_names(root)
    for path in paths:
        text = (Path(path) if argv else root / path).read_text(encoding="utf-8")
        for number, check, detail in lint(text, names):
            print(f"{path}:{number}: [{check}] {detail}")
    return 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
