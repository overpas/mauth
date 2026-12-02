#!/usr/bin/env python3
from __future__ import annotations

import argparse
import json
import math
import posixpath
import re
import subprocess
import sys
from pathlib import Path

HERE = Path(__file__).resolve().parent
SETTINGS = HERE / "settings.json"
TEMPLATE = HERE / "report.html"
PLACEHOLDER = "__IMPACT_DATA__"

SECURITY = re.compile(
    r"^(core|feature)/(lock|db|storage|sync|google)/|\.sq$"
    r"|(Secret|Reveal|Confirm|Prompt|Biometric|Keychain|Keystore|Crypto|Token)[A-Za-z]*\.kt$"
)
ARCHITECTURE = re.compile(
    r"/di/|Graph|Navigat|/nav/|^shared/|^core/arch/|build\.gradle\.kts$|\.toml$|^settings\.gradle"
    r"|AndroidManifest\.xml$|Info\.plist$|\.pbxproj$|^config/|^gradle/"
)
TEST = re.compile(r"/src/\w*Test\w*/|/uiTest/|/ui-test/|iosAppUITests|^scripts/tests/")
SWIFT_URL = re.compile(r'repositoryURL\s*=\s*"([^"]+)"')
CATALOG = "gradle/libs.versions.toml"


class ImpactError(Exception):
    pass


def load_settings(path: Path = SETTINGS) -> dict:
    return json.loads(path.read_text())


def level_of(value: float, medium: float, high: float) -> int:
    if value >= high:
        return 2
    return 1 if value >= medium else 0


def threshold_level(settings: dict, name: str, value: float) -> int:
    t = settings["thresholds"][name]
    return level_of(value, t["medium"], t["high"])


def combine(impact: int, blast: int, deps: int) -> int:
    return max(impact, min(max(blast, deps), impact + 1))


def file_score(settings: dict, level: str, kind: str) -> float:
    return settings["importance"][level]["factor"] * settings["kinds"][kind]["factor"]


def impact_level(settings: dict, files: list[dict]) -> tuple[float, int, bool]:
    total = sum(file_score(settings, f["level"], f["kind"]) for f in files)
    level = threshold_level(settings, "impact", total)
    floor = settings["security_floor"]
    hit = floor["enabled"] and any(
        f["level"] == floor["importance"] and f["kind"] == floor["kind"] for f in files
    )
    minimum = settings["levels"].index(floor["minimum"])
    return total, max(level, minimum) if hit else level, bool(hit and level < minimum)


def anomaly_count(settings: dict, code_lines: int) -> int:
    a = settings["anomalies"]
    return min(a["max"], max(a["min"], math.ceil(code_lines / a["per_lines"])))


def git(repo: Path, *args: str) -> str:
    done = subprocess.run(
        ["git", "-C", str(repo), *args], capture_output=True, text=True, check=False
    )
    if done.returncode != 0:
        raise ImpactError(f"git {' '.join(args)} failed: {done.stderr.strip()}")
    return done.stdout


def is_doc(path: str) -> bool:
    return path.endswith(".md") or path.startswith("docs/")


def group_of(path: str, build_dirs: list[str]) -> str:
    best = max((d for d in build_dirs if d and path.startswith(d + "/")), key=len, default=None)
    if best:
        return best
    return path.split("/")[0] if "/" in path else "(root)"


def suggest(path: str, status: str, similarity: int) -> dict:
    if is_doc(path):
        level, label = "II", "docs, guidelines"
    elif SECURITY.search(path):
        level, label = "I", "security, storage"
    elif ARCHITECTURE.search(path):
        if re.search(r"Navigat|/nav/", path):
            label = "navigation"
        elif re.search(r"/di/|Graph", path):
            label = "DI, graph"
        elif re.search(r"gradle|toml|config/|pbxproj", path):
            label = "build config"
        else:
            label = "architecture"
        level = "II"
    elif path.startswith("feature/") and "/tags/" not in path:
        level, label = ("II", "new user-facing") if status == "A" else ("III", "existing user flow")
    else:
        level, label = "IV", "other"
    if status == "A":
        kind = "creation"
    elif status == "R" and similarity >= 90:
        kind = "refactor"
    else:
        kind = "change"
    return {"level": level, "kind": kind, "label": label}


def diff_files(repo: Path, base: str, head: str) -> list[dict]:
    statuses: dict[str, tuple[str, int]] = {}
    parts = git(repo, "diff", "--name-status", "-z", "-M", base, head).split("\0")
    i = 0
    while i < len(parts) and parts[i]:
        code = parts[i]
        width = 2 if code[0] in "RC" else 1
        statuses[parts[i + width]] = (code[0], int(code[1:] or 0))
        i += 1 + width
    counts: dict[str, tuple[int, int]] = {}
    parts = git(repo, "diff", "--numstat", "-z", "-M", base, head).split("\0")
    i = 0
    while i < len(parts) and parts[i]:
        added, deleted, path = parts[i].split("\t", 2)
        step = 1
        if not path:
            path = parts[i + 2]
            step = 3
        counts[path] = (0 if added == "-" else int(added), 0 if deleted == "-" else int(deleted))
        i += step
    return [
        {"path": p, "status": st, "similarity": sim, "added": counts.get(p, (0, 0))[0],
         "deleted": counts.get(p, (0, 0))[1]}
        for p, (st, sim) in statuses.items()
    ]


def build_dirs_at(repo: Path, rev: str) -> list[str]:
    names = git(repo, "ls-tree", "-r", "--name-only", rev).splitlines()
    return sorted(posixpath.dirname(n) for n in names if posixpath.basename(n) == "build.gradle.kts")


def show(repo: Path, rev: str, path: str) -> str:
    done = subprocess.run(
        ["git", "-C", str(repo), "show", f"{rev}:{path}"], capture_output=True, text=True, check=False
    )
    return done.stdout if done.returncode == 0 else ""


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

        def field(name: str) -> str | None:
            f = re.search(rf'(?<![\w.]){re.escape(name)}\s*=\s*"([^"]*)"', value)
            return f.group(1) if f else None

        if section == "versions":
            literal = re.match(r'^"([^"]*)"', value)
            if literal:
                out["versions"][key] = literal.group(1)
            continue
        version = field("version")
        ref = field("version.ref")
        if section == "libraries":
            module = field("module")
            if module is None and field("group") and field("name"):
                module = f"{field('group')}:{field('name')}"
            if module and ":" in module:
                group, artifact = module.split(":", 1)
                out["libs"][module] = {"group": group, "artifact": artifact, "version": version, "ref": ref}
        elif section == "plugins" and field("id"):
            out["plugins"][field("id")] = {"version": version, "ref": ref}
    return out


def resolve(entry: dict, versions: dict) -> str:
    return entry["version"] or versions.get(entry["ref"] or "", "")


def swift_urls(repo: Path, rev: str) -> set[str]:
    urls: set[str] = set()
    for name in git(repo, "ls-tree", "-r", "--name-only", rev).splitlines():
        if re.fullmatch(r"iosApp/[^/]+\.xcodeproj/project\.pbxproj", name):
            urls.update(SWIFT_URL.findall(show(repo, rev, name)))
    return urls


def find_dependencies(repo: Path, base: str, head: str) -> list[dict]:
    old = parse_catalog(show(repo, base, CATALOG))
    new = parse_catalog(show(repo, head, CATALOG))
    used = {e["group"] for e in old["libs"].values()}
    deps: list[dict] = []
    counted: set[str] = set()
    for module, e in sorted(new["libs"].items()):
        if module in old["libs"]:
            continue
        version = resolve(e, new["versions"])
        if e["group"] in used:
            deps.append({"name": module, "version": version, "kind": "artifact", "counted": False,
                         "reason": "group already in use"})
        elif e["group"] in counted:
            deps.append({"name": module, "version": version, "kind": "artifact", "counted": False,
                         "reason": "same new group"})
        else:
            counted.add(e["group"])
            deps.append({"name": module, "version": version, "kind": "group", "counted": True,
                         "reason": "new group"})
    for pid, e in sorted(new["plugins"].items()):
        if pid not in old["plugins"]:
            deps.append({"name": pid, "version": resolve(e, new["versions"]), "kind": "plugin",
                         "counted": True, "reason": "new plugin"})
    for url in sorted(swift_urls(repo, head) - swift_urls(repo, base)):
        deps.append({"name": url, "version": "", "kind": "swift", "counted": True,
                     "reason": "new Swift package"})
    for key, value in sorted(new["versions"].items()):
        if key in old["versions"] and old["versions"][key] != value:
            deps.append({"name": key, "version": f"{old['versions'][key]} -> {value}", "kind": "version",
                         "counted": False, "reason": "version change"})
    return deps


def collect(repo: Path, base: str, head: str, settings: dict) -> dict:
    build_dirs = build_dirs_at(repo, head)
    modules = [d for d in build_dirs if d and not d.startswith("build-logic")]
    files = []
    for f in diff_files(repo, base, head):
        path = f["path"]
        files.append({
            "path": path,
            "group": group_of(path, build_dirs),
            "added": f["added"],
            "deleted": f["deleted"],
            "status": f["status"],
            "test": bool(TEST.search(path)),
            "doc": is_doc(path),
            "suggestion": suggest(path, f["status"], f["similarity"]),
        })
    code = [f for f in files if not f["doc"]]
    lines = sum(f["added"] + f["deleted"] for f in code)
    return {
        "base": git(repo, "rev-parse", base).strip(),
        "head": git(repo, "rev-parse", head).strip(),
        "files": files,
        "modules": modules,
        "changed_modules": sorted({f["group"] for f in files if f["group"] in modules}),
        "totals": {"files": len(code), "lines": lines},
        "anomaly_count": anomaly_count(settings, lines),
        "dependencies": find_dependencies(repo, base, head),
    }


def validate_judged(settings: dict, collected: dict, judged: dict) -> None:
    known = {f["path"] for f in collected["files"]}
    for path, j in judged.get("files", {}).items():
        if path not in known:
            raise ImpactError(f"judged path not in collected files: {path}")
        if j.get("level") not in settings["importance"]:
            raise ImpactError(f"unknown level {j.get('level')!r} for {path}")
        if j.get("kind") not in settings["kinds"]:
            raise ImpactError(f"unknown kind {j.get('kind')!r} for {path}")
    anomalies = judged.get("anomalies", [])
    if len(anomalies) > collected["anomaly_count"]:
        raise ImpactError(f"{len(anomalies)} anomalies, at most {collected['anomaly_count']} allowed")
    for a in anomalies:
        for line in a.get("snippet", []):
            if line.get("type") not in ("added", "deleted", "context"):
                raise ImpactError(f"unknown snippet line type {line.get('type')!r}")


def build_report(settings: dict, collected: dict, judged: dict) -> dict:
    validate_judged(settings, collected, judged)
    j_files = judged.get("files", {})
    files = []
    for f in collected["files"]:
        j = j_files.get(f["path"])
        pick = j or f["suggestion"]
        files.append({
            "path": f["path"], "group": f["group"], "added": f["added"], "deleted": f["deleted"],
            "test": f["test"], "doc": f["doc"], "level": pick["level"], "kind": pick["kind"],
            "label": pick.get("label", ""), "judged": j is not None,
            "score": file_score(settings, pick["level"], pick["kind"]),
        })
    code = [f for f in files if not f["doc"]]
    tests = [f for f in code if f["test"]]
    lines = sum(f["added"] + f["deleted"] for f in code)
    total, impact, floor_applied = impact_level(settings, files)
    blast_parts = {
        "modules": threshold_level(settings, "modules", len(collected["changed_modules"])),
        "files": threshold_level(settings, "files", len(code)),
        "lines": threshold_level(settings, "lines", lines),
    }
    blast = max(blast_parts.values())
    deps_notes = judged.get("dependencies", {})
    deps = [dict(d, purpose=deps_notes.get(d["name"], "")) for d in collected["dependencies"]]
    dep_count = sum(1 for d in deps if d["counted"])
    dep_level = threshold_level(settings, "dependencies", dep_count)
    groups: dict[str, list[dict]] = {}
    for f in files:
        groups.setdefault(f["group"], []).append(f)
    modules = []
    for name, fs in groups.items():
        fs.sort(key=lambda f: (-f["score"], -(f["added"] + f["deleted"]), f["path"]))
        modules.append({"name": name, "score": sum(f["score"] for f in fs), "files": fs})
    modules.sort(key=lambda m: (-m["score"], -len(m["files"]), m["name"]))
    level_i = lambda s: settings["levels"][s]
    return {
        "meta": {
            "title": judged.get("title", ""), "summary": judged.get("summary", ""),
            "base": collected["base"], "head": collected["head"],
        },
        "overall": level_i(combine(impact, blast, dep_level)),
        "blast": {
            "level": level_i(blast),
            "modules": {"value": len(collected["changed_modules"]), "total": len(collected["modules"]),
                        "level": level_i(blast_parts["modules"])},
            "files": {"value": len(code), "level": level_i(blast_parts["files"])},
            "lines": {"value": lines, "added": sum(f["added"] for f in code),
                      "deleted": sum(f["deleted"] for f in code), "level": level_i(blast_parts["lines"])},
            "tests": {"files": len(tests), "lines": sum(f["added"] + f["deleted"] for f in tests)},
        },
        "impact": {
            "level": level_i(impact), "value": total, "floor_applied": floor_applied,
            "top_share": round(
                100 * sum(f["score"] for f in files if f["level"] == next(iter(settings["importance"])))
                / total
            ) if total else 0,
        },
        "dependencies": {"level": level_i(dep_level), "count": dep_count, "items": deps},
        "modules": modules,
        "anomalies": judged.get("anomalies", []),
        "anomaly_count": collected["anomaly_count"],
        "checked": judged.get("checked", []),
        "unjudged": sum(1 for f in files if not f["judged"]),
        "settings": settings,
    }


def render(directory: Path) -> dict:
    settings = load_settings()
    collected = json.loads((directory / "collected.json").read_text())
    judged_path = directory / "judged.json"
    judged = json.loads(judged_path.read_text()) if judged_path.exists() else {}
    report = build_report(settings, collected, judged)
    payload = json.dumps(report, indent=2)
    (directory / "data.json").write_text(payload)
    embedded = payload.replace("</", "<\\/")
    (directory / "index.html").write_text(TEMPLATE.read_text().replace(PLACEHOLDER, embedded))
    return {
        "overall": report["overall"], "blast": report["blast"]["level"],
        "impact": report["impact"]["level"], "dependencies": report["dependencies"]["level"],
    }


def main(argv: list[str] | None = None) -> int:
    parser = argparse.ArgumentParser(prog="impact.py")
    sub = parser.add_subparsers(dest="command", required=True)
    c = sub.add_parser("collect")
    c.add_argument("--base", required=True)
    c.add_argument("--head", required=True)
    c.add_argument("--out", required=True)
    c.add_argument("--repo", default=".")
    r = sub.add_parser("render")
    r.add_argument("--dir", required=True)
    args = parser.parse_args(argv)
    try:
        if args.command == "collect":
            out = Path(args.out)
            out.mkdir(parents=True, exist_ok=True)
            data = collect(Path(args.repo), args.base, args.head, load_settings())
            (out / "collected.json").write_text(json.dumps(data, indent=2))
            print(str(out / "collected.json"))
        else:
            print(json.dumps(render(Path(args.dir))))
    except (ImpactError, OSError, ValueError, KeyError) as error:
        print(f"impact.py: {error}", file=sys.stderr)
        return 2
    return 0


if __name__ == "__main__":
    sys.exit(main())
