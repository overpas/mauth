#!/usr/bin/env python3
from __future__ import annotations

import argparse
import json
import re
import subprocess
import sys
from pathlib import Path

SWIFT_URL = re.compile(r'repositoryURL\s*=\s*"([^"]+)"')
CATALOG = "gradle/libs.versions.toml"


class ImpactError(Exception):
    pass


def git(repo: Path, *args: str) -> str:
    done = subprocess.run(["git", "-C", str(repo), *args], capture_output=True, text=True, check=False)
    if done.returncode != 0:
        raise ImpactError(f"git {' '.join(args)} failed: {done.stderr.strip()}")
    return done.stdout


def tree(repo: Path, rev: str) -> set[str]:
    return {n for n in git(repo, "ls-tree", "-r", "--full-tree", "--name-only", "-z", rev).split("\0") if n}


def show(repo: Path, rev: str, names: set[str], path: str) -> str:
    return git(repo, "show", f"{rev}:{path}") if path in names else ""


def catalog_field(value: str, name: str) -> str | None:
    f = re.search(rf'(?<![\w.]){re.escape(name)}\s*=\s*"([^"]*)"', value)
    return f.group(1) if f else None


def parse_catalog(text: str) -> dict:
    out: dict = {"versions": {}, "libs": {}, "plugins": {}}
    section = ""
    for raw in text.splitlines():
        line = raw.strip()
        header = re.match(r"^\[(\w+)\]$", line)
        if header:
            section = header.group(1)
            continue
        m = re.match(r"^([\w.-]+)\s*=\s*(.+)$", line)
        if not m:
            continue
        key, value = m.groups()
        literal = re.match(r'^"([^"]*)"', value)
        if section == "versions":
            if literal:
                out["versions"][key] = literal.group(1)
            continue
        if literal and section == "libraries" and literal.group(1).count(":") >= 1:
            parts = literal.group(1).split(":")
            out["libs"][f"{parts[0]}:{parts[1]}"] = {
                "group": parts[0], "artifact": parts[1],
                "version": parts[2] if len(parts) > 2 else None, "ref": None,
            }
            continue
        if literal and section == "plugins":
            pid, _, plugin_version = literal.group(1).partition(":")
            out["plugins"][pid] = {"version": plugin_version or None, "ref": None}
            continue
        version = catalog_field(value, "version")
        ref = catalog_field(value, "version.ref")
        plugin_id = catalog_field(value, "id")
        if section == "libraries":
            module = catalog_field(value, "module")
            group = catalog_field(value, "group")
            name = catalog_field(value, "name")
            if module is None and group and name:
                module = f"{group}:{name}"
            if module and ":" in module:
                group, artifact = module.split(":", 1)
                out["libs"][module] = {"group": group, "artifact": artifact, "version": version, "ref": ref}
        elif section == "plugins" and plugin_id:
            out["plugins"][plugin_id] = {"version": version, "ref": ref}
    return out


def resolve(entry: dict, versions: dict) -> str:
    return entry["version"] or versions.get(entry["ref"] or "", "")


def swift_urls(repo: Path, rev: str, names: set[str]) -> set[str]:
    urls: set[str] = set()
    for name in sorted(names):
        if re.fullmatch(r"iosApp/[^/]+\.xcodeproj/project\.pbxproj", name):
            urls.update(SWIFT_URL.findall(show(repo, rev, names, name)))
    return urls


def find_dependencies(repo: Path, base: str, head: str, base_names: set[str], head_names: set[str]) -> list[dict]:
    old = parse_catalog(show(repo, base, base_names, CATALOG))
    new = parse_catalog(show(repo, head, head_names, CATALOG))
    used = {e["group"] for e in old["libs"].values()}
    deps: list[dict] = []
    counted: set[str] = set()
    for module, e in sorted(new["libs"].items()):
        if module in old["libs"]:
            continue
        version = resolve(e, new["versions"])
        if e["group"] in used:
            deps.append({"name": module, "version": version, "kind": "library", "counted": False,
                         "reason": "group already in use"})
        elif e["group"] in counted:
            deps.append({"name": module, "version": version, "kind": "library", "counted": False,
                         "reason": "same new group"})
        else:
            counted.add(e["group"])
            deps.append({"name": e["group"], "version": version, "kind": "library", "counted": True,
                         "reason": "new group"})
    for pid, e in sorted(new["plugins"].items()):
        if pid not in old["plugins"]:
            deps.append({"name": pid, "version": resolve(e, new["versions"]), "kind": "plugin",
                         "counted": True, "reason": "new plugin"})
    for url in sorted(swift_urls(repo, head, head_names) - swift_urls(repo, base, base_names)):
        deps.append({"name": url, "version": "", "kind": "swift", "counted": True,
                     "reason": "new Swift package"})
    for key, value in sorted(new["versions"].items()):
        if key in old["versions"] and old["versions"][key] != value:
            deps.append({"name": key, "version": f"{old['versions'][key]} -> {value}", "kind": "version",
                         "counted": False, "reason": "version change"})
    for section in ("libs", "plugins"):
        for name, e in sorted(new[section].items()):
            before = old[section].get(name)
            if before and before["version"] and e["version"] and before["version"] != e["version"]:
                deps.append({"name": name, "version": f"{before['version']} -> {e['version']}", "kind": "version",
                             "counted": False, "reason": "version change"})
    return deps


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(description="Print the new and changed dependencies between two revisions as JSON.")
    parser.add_argument("--base", required=True)
    parser.add_argument("--head", required=True)
    args = parser.parse_args(argv)
    repo = Path(".")
    try:
        deps = find_dependencies(repo, args.base, args.head, tree(repo, args.base), tree(repo, args.head))
    except ImpactError as error:
        print(error, file=sys.stderr)
        return 1
    print(json.dumps(deps))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
