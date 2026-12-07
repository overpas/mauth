#!/usr/bin/env python3
from __future__ import annotations

import os
import shutil
import sys

import device


def problems(tool, path):
    if tool == "gradle":
        found = []
        if not os.access(device.ROOT / "gradlew", os.X_OK):
            found.append("./gradlew is missing or not executable")
        sdk = device.sdk_dir()
        if sdk is None or not sdk.is_dir():
            found.append("sdk.dir in local.properties does not point to an Android SDK")
        return found
    if shutil.which(tool, path=path) is None:
        return ["gitleaks is missing: install it with brew install gitleaks" if tool == "gitleaks" else f"{tool} is missing"]
    return []


def main(argv=None):
    tools = sys.argv[1:] if argv is None else argv
    path = device.tool_path()
    found = [problem for tool in tools for problem in problems(tool, path)]
    for problem in found:
        print(problem)
    return 1 if found else 0


if __name__ == "__main__":
    raise SystemExit(main())
