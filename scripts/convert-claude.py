#!/usr/bin/env python3
"""Convert project Claude agents and skills to Codex definitions."""
from __future__ import annotations

import argparse
import hashlib
import os
from pathlib import Path
import re
import shutil
import sys
import tempfile

import yaml


ROOT = Path(__file__).resolve().parents[1]
AGENTS = ROOT / ".claude" / "agents"
SKILLS = ROOT / ".claude" / "skills"


class Error(Exception):
    pass


class Loader(yaml.SafeLoader):
    pass


def construct_mapping(loader, node, deep=False):
    mapping = {}
    for key_node, value_node in node.value:
        key = loader.construct_object(key_node, deep=deep)
        if key in mapping:
            raise yaml.constructor.ConstructorError(None, None, f"duplicate key {key!r}", key_node.start_mark)
        mapping[key] = loader.construct_object(value_node, deep=deep)
    return mapping


Loader.add_constructor(yaml.resolver.BaseResolver.DEFAULT_MAPPING_TAG, construct_mapping)


def frontmatter(path):
    text = path.read_text(encoding="utf-8")
    if not text.startswith("---"):
        raise Error(f"{path.relative_to(ROOT)}: missing frontmatter")
    parts = text.split("---", 2)
    if len(parts) != 3:
        raise Error(f"{path.relative_to(ROOT)}: malformed frontmatter")
    try:
        metadata = yaml.load(parts[1], Loader=Loader)
    except yaml.YAMLError as exc:
        raise Error(f"{path.relative_to(ROOT)}: malformed frontmatter: {exc}") from exc
    if not isinstance(metadata, dict):
        raise Error(f"{path.relative_to(ROOT)}: frontmatter must be a mapping")
    return metadata, parts[2]


def safe_name(name, source):
    if not isinstance(name, str) or not re.fullmatch(r"[a-z0-9]+(?:-[a-z0-9]+)*", name):
        raise Error(f"{source}: unsafe or missing name")
    return name


def quote(value):
    escaped = value.replace("\\", "\\\\").replace('"', '\\"').replace("\n", "\\n")
    return '"' + escaped + '"'


def convert_text(text):
    if text.startswith("\n"):
        text = text[1:]
    text = text.replace("$ARGUMENTS", "the user input supplied with this skill invocation")
    text = re.sub(r"(?<![\w./-])/tasks\b", "Codex agent threads", text)
    text = text.replace("`Codex agent threads`", "Codex agent threads")
    text = re.sub(r"/skill:([a-z0-9][a-z0-9-]*)", r"$\1", text)
    text = re.sub(r"(?<![\w./-])/(?!tmp\b|var\b|usr\b|home\b)([a-z][a-z0-9-]*)(?![\w-])", r"$\1", text)
    text = text.replace("`/${command}`", "`${command}`")
    text = text.replace("`/{command}`", "`${command}`")
    text = re.sub(r"\.claude/agents/([a-z0-9-]+)\.md", r".codex/agents/\1.toml", text)
    text = text.replace("Read the role file and follow its body", "Read the linked agent and adopt its `developer_instructions`")
    text = text.replace("read no file, just be the `helper`", "use the helper role without a linked file")
    return text


def validate_path(path):
    current = path
    while current != ROOT.parent:
        if current.exists() and current.is_symlink():
            raise Error(f"unsafe symlink destination: {path}")
        if current == ROOT:
            break
        current = current.parent


def validate_source(path):
    current = path
    while current != ROOT.parent:
        if current.is_symlink():
            raise Error(f"unsafe symlink source: {path.relative_to(ROOT)}")
        if current == ROOT:
            break
        current = current.parent


def add_output(outputs, path, content, source):
    validate_path(path)
    if path in outputs:
        raise Error(f"output collision: {source}")
    outputs[path] = (content, source)


def render_agent(path, outputs, warnings, names):
    validate_source(path)
    metadata, body = frontmatter(path)
    source = str(path.relative_to(ROOT))
    allowed = {"name", "description", "model", "effort", "tools"}
    unknown = set(metadata) - allowed
    if unknown:
        raise Error(f"{source}: unsupported fields: {', '.join(sorted(unknown))}")
    name = safe_name(metadata.get("name"), source)
    if name in names:
        raise Error(f"{source}: duplicate name {name}")
    names.add(name)
    if not isinstance(metadata.get("description"), str) or not isinstance(metadata.get("effort"), str):
        raise Error(f"{source}: description and effort are required strings")
    if "model" not in metadata:
        raise Error(f"{source}: model is required")
    if "tools" in metadata:
        if name != "solution-reviewer" or metadata["tools"] != "Read, Grep, Glob, Bash, Skill":
            raise Error(f"{source}: unsupported tool allowlist")
        warnings.append(f"unsupported {source}: tool allowlist has no exact Codex mapping")
    lines = [f"name = {quote(name)}", f"description = {quote(metadata['description'])}", f"model_reasoning_effort = {quote(metadata['effort'])}"]
    if name == "solution-reviewer":
        lines.append('sandbox_mode = "read-only"')
    lines.append(f"developer_instructions = {quote(convert_text(body))}")
    add_output(outputs, ROOT / ".codex" / "agents" / f"{name}.toml", "\n".join(lines) + "\n", source)


def render_skill(path, outputs, names):
    validate_source(path)
    metadata, body = frontmatter(path)
    source = str(path.relative_to(ROOT))
    allowed = {"name", "description", "argument-hint", "compatibility", "metadata", "user-invocable", "disable-model-invocation"}
    unknown = set(metadata) - allowed
    if unknown:
        raise Error(f"{source}: unsupported fields: {', '.join(sorted(unknown))}")
    name = safe_name(metadata.get("name"), source)
    if not isinstance(metadata.get("description"), str):
        raise Error(f"{source}: description is required")
    if "compatibility" in metadata and not isinstance(metadata["compatibility"], str):
        raise Error(f"{source}: compatibility must be a string")
    if "metadata" in metadata and not isinstance(metadata["metadata"], dict):
        raise Error(f"{source}: metadata must be a mapping")
    if "argument-hint" in metadata and not isinstance(metadata["argument-hint"], str):
        raise Error(f"{source}: argument-hint must be a string")
    if "user-invocable" in metadata and not isinstance(metadata["user-invocable"], bool):
        raise Error(f"{source}: user-invocable must be boolean")
    if "disable-model-invocation" in metadata and not isinstance(metadata["disable-model-invocation"], bool):
        raise Error(f"{source}: disable-model-invocation must be boolean")
    if metadata.get("user-invocable", True) is not True or metadata.get("disable-model-invocation", False) is not False:
        raise Error(f"{source}: unsupported invocation defaults")
    result = {key: metadata[key] for key in ("name", "description", "compatibility", "metadata") if key in metadata}
    header = "---\n" + yaml.safe_dump(result, sort_keys=False).strip() + "\n---\n"
    guidance = ""
    if "argument-hint" in metadata:
        guidance = f"\nUse the user input supplied with this skill invocation. Argument guidance: {metadata['argument-hint']}\n"
    add_output(outputs, ROOT / ".agents" / "skills" / name / "SKILL.md", header + guidance + convert_text(body), source)
    if name in names:
        raise Error(f"{source}: duplicate name {name}")
    names.add(name)
    for resource in sorted(path.parent.rglob("*")):
        if resource.is_file() and resource.name != "SKILL.md":
            relative = resource.relative_to(path.parent)
            destination = ROOT / ".agents" / "skills" / name / relative
            if resource.suffix.lower() in {".md", ".txt", ".yaml", ".yml", ".toml"}:
                content = convert_text(resource.read_text(encoding="utf-8"))
            else:
                content = resource.read_bytes()
            add_output(outputs, destination, content, str(resource.relative_to(ROOT)))


def main(argv=None):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--dry-run", action="store_true")
    args = parser.parse_args(argv)
    outputs = {}
    warnings = []
    names = set()
    try:
        agent_names = set()
        for path in sorted(AGENTS.glob("*.md")):
            render_agent(path, outputs, warnings, agent_names)
        for path in sorted(SKILLS.glob("*/SKILL.md")):
            render_skill(path, outputs, names)
        statuses = []
        for path, (content, source) in sorted(outputs.items()):
            if isinstance(content, str):
                content = content.encode()
            if path.exists() and path.is_dir():
                raise Error(f"destination is a directory: {path}")
            status = "unchanged" if path.exists() and path.read_bytes() == content else ("updated" if path.exists() else "created")
            statuses.append((status, path, content))
        if not args.dry_run:
            for status, path, content in statuses:
                if status == "unchanged":
                    continue
                path.parent.mkdir(parents=True, exist_ok=True)
                fd, temporary = tempfile.mkstemp(prefix=f".{path.name}.", dir=path.parent)
                try:
                    with os.fdopen(fd, "wb") as handle:
                        handle.write(content)
                        handle.flush()
                        os.fsync(handle.fileno())
                    os.replace(temporary, path)
                finally:
                    if os.path.exists(temporary):
                        os.unlink(temporary)
        for warning in sorted(set(warnings)):
            print(warning)
        for status, path, _ in statuses:
            print(f"{status} {path.relative_to(ROOT)}")
        return 0
    except (Error, OSError, UnicodeError) as exc:
        print(f"error: {exc}", file=sys.stderr)
        return 1


if __name__ == "__main__":
    raise SystemExit(main())
