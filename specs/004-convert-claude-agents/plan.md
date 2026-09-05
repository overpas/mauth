# Implementation Plan: Convert Claude definitions to Codex

**Branch**: `004-convert-claude-agents` | **Date**: 2026-09-05 | **Spec**: [spec.md](spec.md)

## Summary and technical context

Add a Python 3.9+ CLI at `scripts/convert-claude.py` that converts the current project definitions and bundled resources. Discover inputs without fixed counts; this checkout has seven agents and fourteen skills.

Use PyYAML safe loading with duplicate-key rejection for source frontmatter and YAML output, and the Python standard library for CLI handling, traversal, TOML string escaping, comparison, and atomic replacement. Use `unittest` and the test-only `tomli` dependency to parse TOML on Python 3.9; [research.md](research.md) records why these dependencies replace custom parsers.

The tool runs on a local filesystem with no network at conversion time, and derives the repository from its script location. This small repository requires no throughput target, database, Gradle module, config registration, or extension interface.

## Design and structure

| File | Ownership |
| --- | --- |
| `scripts/convert-claude.py` | Discovery, validation, reference conversion, rendering, status reporting, and writes |
| `scripts/tests/test_convert_claude.py` | Public CLI acceptance tests in isolated temporary projects |
| `specs/004-convert-claude-agents/` | Spec, plan, research, data model, CLI contract, quickstart, checklist, tasks, and verification results |

Use a single conversion pipeline: discover sources, validate metadata and names, render all output bytes, validate every destination, classify changes, then optionally write. Keep rules in the functions that own them, use private names for internal operations, and add no abstract interfaces or configuration for future formats.

Agent output includes `name`, `description`, `developer_instructions`, and mapped `model_reasoning_effort`; omit `model` so Codex inherits the selected model. The current `solution-reviewer` adds `sandbox_mode = "read-only"`, preserves its no-edit instructions, and emits a warning that `Read, Grep, Glob, Bash, Skill` has no exact tool-allowlist mapping; changed allowlists and other unsupported behavioral metadata fail.

Skill output preserves supported identity fields, compatibility, and metadata; remove `user-invocable: true` and `disable-model-invocation: false` only, and move `argument-hint` into body guidance. Convert slash skill invocations, dynamic hook examples, argument placeholders, role links with adoption guidance, and the tasks UI reference in all supported text bodies and resources; copy binary resources unchanged.

Sort discovery and output reports; compare rendered bytes before writing and replace changed files with a temporary sibling plus `os.replace`. Reject malformed YAML, duplicate keys or names, unsafe names, symlink sources or destinations and ancestor symlinks, path collisions, and file/directory conflicts before creating output directories; [contracts/cli.md](contracts/cli.md) defines the write boundary.

## Constitution check

| Principles | Design gate and review evidence |
| --- | --- |
| I–III | Short intent names, one owner per rule, private helpers, and no published mutable state; review the converter diff. |
| IV–VII | One CLI file, two justified parser dependencies, collection discovery, no speculative abstractions, and no module changes; review imports and affected paths. |
| VIII–IX | All functional changes are behavioral and require failing CLI tests before implementation; map requirements to tasks and record actual command results. |
| X–XI | No comments, dead code, suppressions, or untracked TODOs; safe parsing and path validation protect every input and output boundary with failure-before-write tests. |

Pre-research and post-design checks pass with no constitution exception or amendment. The existing secret-storage debt and application behavior are unaffected.

Execute `allTests` and `koverVerify` through the `gradle-run` wrapper, then Android E2E and iOS E2E sequentially; an Android emulator and iOS simulator must never run together. Record every result truthfully, including a suite that cannot run, and complete all workflow stages before claiming completion.

## Verification and delivery

The primary command is `uv run --with pyyaml --with tomli python -m unittest discover -s scripts/tests`; tests invoke copied scripts from another working directory and inspect parsed files, resources, return codes, reports, content, and timestamps. Use fresh temporary project copies for generated outputs and preserve all live `.claude`, project instructions, global settings, and Codex configuration.

Deliver only converter, tests, and feature records on a committed, clean, unmerged branch. [quickstart.md](quickstart.md) gives runnable checks, and `tasks.md` will assign one serial coder per cohesive story with tests written first.
