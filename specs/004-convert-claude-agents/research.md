# Research: Claude definition conversion

## Target formats

**Decision**: Write standalone `.codex/agents/<name>.toml` and `.agents/skills/<name>/SKILL.md`, using `$skill-name` invocations. The parent verified the [official agent format](https://learn.chatgpt.com/docs/agent-configuration/subagents) and [project skill format](https://learn.chatgpt.com/docs/build-skills); standalone agent files need no config registration.

**Decision**: Omit agent `model`, map effort, and use a read-only sandbox for `solution-reviewer`. Explicit Claude model aliases do not select a Codex model; a sandbox enforces the reviewer's no-write boundary but cannot reproduce its exact tool allowlist.

## Parsing and serialization

**Decision**: Use PyYAML's safe loader with duplicate mapping-key checks and reject unknown metadata instead of inferring behavior. A custom frontmatter parser would need to reproduce YAML scalars, nested metadata, block text, and error handling, which adds complexity and risk.

**Decision**: Use `tomli` only in tests for Python 3.9 support and serialize the small fixed TOML schema with escaped basic strings from standard library facilities. Python 3.9 has no TOML parser, while a production TOML writing dependency is unnecessary for fixed string fields.

## Files and references

**Decision**: Render and validate the complete output set before mutation, use sorted paths and byte comparison, and replace each changed file atomically. Whole-run rollback after an operating-system failure is outside scope; direct writes could leave a partial file and are rejected.

**Decision**: Convert references only where they are invocation or role syntax, preserve ordinary filesystem paths and non-reference text, and copy binary resources unchanged. Source and destination symlinks fail because following them can escape project ownership or write outside the intended tree.

## Test boundary

**Decision**: Exercise the CLI with real temporary files and parse its target formats; use no mocks or tests of private functions. Tests remain independent, state scenario data inline, use one assertion per test, avoid helpers inside test classes, and compare fixed or captured observable outcomes rather than recomputing converter rules.

**Decision**: Use copied current definitions for full-source coverage and small literal definitions for isolated error cases. These checks require no device or network once dependencies are available; no unresolved research question remains.
