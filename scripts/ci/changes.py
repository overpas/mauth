#!/usr/bin/env python3
from __future__ import annotations

import argparse
import hashlib
import json
from pathlib import Path
import re
import subprocess
import sys


DETEKT = "detekt"
LINT = "lint"
UNIT = "unit-tests-and-coverage"
IOS_UNIT = "ios-unit-tests"
SCRIPTS = "scripts"
DESKTOP_E2E = "desktop-e2e"
ANDROID_E2E = "android-e2e"
IOS_E2E = "ios-e2e"
JOBS = (DETEKT, LINT, UNIT, IOS_UNIT, SCRIPTS, DESKTOP_E2E, ANDROID_E2E, IOS_E2E)
ALL = frozenset(JOBS)
GRADLE = ALL - {SCRIPTS}
E2E = frozenset({DESKTOP_E2E, ANDROID_E2E, IOS_E2E})
JVM_CHECKS = frozenset({DETEKT, LINT, UNIT})
SOURCE_SET = r"(core/.+|feature/.+|shared)/src/"
RULES = tuple(
    (re.compile(pattern), jobs)
    for pattern, jobs in (
        (r"docs/.+|(.+/)?README\.md", frozenset()),
        (r"\.github/(ISSUE_TEMPLATE/.+|PULL_REQUEST_TEMPLATE/.+|pull_request_template\.md)", frozenset()),
        (r"\.github/workflows/(baseline-profile|pr-title|qa-distribution|release)\.yml", frozenset()),
        (r"\.github/actions/android-emulator/.+", frozenset({ANDROID_E2E})),
        (r"\.github/actions/setup-gradle/.+", GRADLE),
        (r"scripts/ci/.+", ALL),
        (r"scripts/(device-lock\.sh|run-configs-smoke\.sh|smoke/.+)", E2E | {SCRIPTS}),
        (r"scripts/desktop-.+\.sh", frozenset({SCRIPTS, DESKTOP_E2E})),
        (r"scripts/android-.+\.sh|core/ui-test/camera/scripts/.+", frozenset({SCRIPTS, ANDROID_E2E})),
        (r"scripts/ios-.+\.sh", frozenset({SCRIPTS, IOS_E2E})),
        (r"scripts/.+|\.(agent-kit|claude|claude-plugin)/.+|config/git-hooks/.+", frozenset({SCRIPTS})),
        (r"(AGENTS|CLAUDE)\.md|\.gitignore|\.gitleaks\.toml|\.worktreeinclude", frozenset({SCRIPTS})),
        (r"\.run/androidApp\.run\.xml", frozenset({DESKTOP_E2E, ANDROID_E2E})),
        (r"\.run/desktopApp\.run\.xml", frozenset({DESKTOP_E2E})),
        (r"\.run/iphoneApp\.run\.xml", frozenset({DESKTOP_E2E, IOS_E2E})),
        (r"config/detekt/.+", frozenset({DETEKT})),
        (r"config/lint/.+", frozenset({LINT})),
        (r"androidApp/.+", JVM_CHECKS | {ANDROID_E2E}),
        (r"desktopApp/.+", frozenset({DETEKT, UNIT, DESKTOP_E2E})),
        (r"iosApp/.+", frozenset({IOS_E2E})),
        (SOURCE_SET + r"(androidMain|androidDeviceTest)/.+", JVM_CHECKS | {ANDROID_E2E}),
        (SOURCE_SET + r"jvmMain/.+", JVM_CHECKS | {DESKTOP_E2E}),
        (SOURCE_SET + r"(androidHostTest|jvmTest)/.+", JVM_CHECKS),
        (SOURCE_SET + r"iosMain/.+", frozenset({DETEKT, IOS_UNIT, IOS_E2E})),
        (SOURCE_SET + r"iosTest/.+", frozenset({DETEKT, IOS_UNIT})),
        (SOURCE_SET + r"(commonTest|uiTest)/.+", JVM_CHECKS | {IOS_UNIT}),
        (r"(core|feature|shared|build-logic|gradle)/.+", GRADLE),
        (r"(build|settings)\.gradle\.kts|gradle\.properties|gradlew(\.bat)?", GRADLE),
    )
)


def changed_files(repo: str, base: str) -> list[str]:
    command = ["git", "-C", repo, "diff", "--name-only", "--no-renames", "-z", base, "HEAD"]
    output = subprocess.run(command, check=True, capture_output=True, text=True).stdout
    return [name for name in output.split("\0") if name]


def jobs_for(name: str) -> frozenset[str]:
    return next((jobs for pattern, jobs in RULES if pattern.fullmatch(name)), ALL)


def fingerprints(repo: str) -> dict[str, str]:
    command = ["git", "-C", repo, "ls-tree", "-r", "-z", "--full-tree", "HEAD"]
    output = subprocess.run(command, check=True, capture_output=True, text=True).stdout
    entries = [(entry, jobs_for(entry.split("\t", 1)[1])) for entry in output.split("\0") if entry]
    return {
        job: hashlib.sha256("\0".join(entry for entry, jobs in entries if job in jobs).encode()).hexdigest()
        for job in JOBS
    }


def passed_keys(path: str | None) -> frozenset[str]:
    if path is None or not Path(path).is_file():
        return frozenset()
    return frozenset(Path(path).read_text(encoding="utf-8").split())


def main(argv: list[str]) -> int:
    parser = argparse.ArgumentParser(description="Print which CI jobs the changed files need and no earlier run passed.")
    parser.add_argument("--repo", default=".")
    parser.add_argument("--base", required=True)
    parser.add_argument("--passed")
    args = parser.parse_args(argv)

    names = changed_files(args.repo, args.base)
    needed = frozenset() if names else ALL
    for name in names:
        jobs = jobs_for(name)
        print(f"{name}: {', '.join(sorted(jobs)) or 'no jobs'}", file=sys.stderr)
        needed |= jobs
    keys = fingerprints(args.repo)
    passed = passed_keys(args.passed)
    for job in JOBS:
        reused = job in needed and f"passed-{job}-{keys[job]}" in passed
        if reused:
            print(f"{job} passed before with the same files", file=sys.stderr)
        print(f"{job}={json.dumps(job in needed and not reused)}")
    print(f"keys={json.dumps(keys)}")
    return 0


if __name__ == "__main__":
    raise SystemExit(main(sys.argv[1:]))
