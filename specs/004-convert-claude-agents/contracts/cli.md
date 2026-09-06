# CLI Contract: Convert Claude definitions

## Invocation

Run `uv run --with pyyaml python scripts/convert-claude.py [--dry-run]` with Python 3.9 or later. `--help` describes the command without converting, and the project root is the parent of the script's `scripts` directory regardless of the working directory.

## Output

A successful run lists created, updated, and unchanged destination paths in deterministic order and reports unsupported mappings. `--dry-run` lists the same planned statuses without creating, changing, or removing any file or directory.

The exact current `solution-reviewer` tool allowlist produces an explicit unsupported-mapping warning with its source path, while the generated agent remains read-only. This warning alone does not fail conversion; other unsupported metadata or values produce a file-specific error and nonzero status.

## Safety and writes

Validate every source and rendered destination before creating directories or replacing files; errors include malformed frontmatter, duplicate keys or names, unsafe paths, source or destination symlinks, ancestor symlinks, output collisions, and file/directory conflicts. Destination checks cover existing ancestors and the final file, including dangling symlinks.

Changed matching files are replaced without confirmation using an atomic same-directory replacement, and identical files retain content and timestamps. Unrelated and stale output files remain intact; a later operating-system failure need not roll back prior successful replacements.

## Generated content

Agent TOML inherits the Codex model by omitting `model`; its instruction text keeps the source body except required reference conversion. Skill YAML keeps names, descriptions, compatibility, and metadata, removes only supported default invocation fields, and retains argument hints as invocation-input guidance.

Required reference forms include `/skill-name`, `/skill:speckit-...`, `/{command}`, `$ARGUMENTS`, `.claude/agents/<name>.md`, and Claude `/tasks` UI guidance. Role references become `.codex/agents/<name>.toml` with instructions to adopt `developer_instructions`; ordinary paths and binary resources retain their meaning and bytes.
