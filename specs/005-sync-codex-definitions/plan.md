# Implementation Plan: Synchronize Codex definitions

**Branch**: `005-sync-codex-definitions` | **Date**: 2026-09-05 | **Spec**: [spec.md](spec.md)

## Summary

Extend the current converter with an editable model mapping and deletion of project Codex definitions absent from Claude. Build one fully validated operation set before mutation, retain atomic file replacement, and delete stale definitions only after updates succeed.

## Technical Context

**Language/Version**: Python 3.9+; verify compatibility with `/usr/bin/python3` (3.9.6).

**Dependencies**: Existing PyYAML for safe YAML parsing and test-only tomli for Python 3.9 TOML validation; no added dependency is needed. Reuse the duplicate-key-rejecting safe loader instead of writing a YAML parser.

**Storage and platform**: Local project files, exercised through subprocess CLI tests in isolated temporary directories on macOS. No network, app behavior, Gradle module, or global configuration changes.

**Scale and constraints**: Current project agent/skill definitions; deterministic traversal, no performance threshold, no whole-run rollback. Source definitions and affected destination paths are untrusted; validate them before writes and deletions.

## Constitution Check

| Principles | Before research and after design |
|---|---|
| I–III: naming, ownership, isolation | Keep names concise, no code comments, and place mapping validation and filesystem operation ownership in the existing converter; publish no new module API. |
| IV–VII: simplicity, reuse, growth, modules | Use a data-driven mapping, shared preflight, and standard filesystem operations; no interfaces, flags, manifest, dependency, or Gradle module is added. |
| VIII–IX: testability and evidence | Mapping, deletion, and validation are behavioral changes requiring failing CLI tests first; each task names its proof command and every FR has task coverage. |
| X–XI: clean change and security | Replace obsolete inheritance/stale-output expectations, remove orphaned logic, validate symlinks and input shapes, and report warnings and failures truthfully. |

Both design checks pass without an amendment; implementation compliance and test evidence remain review gates. Product engineer records all eight stage executions and runs the four constitution commands after convergence, with device platforms strictly sequential.

## Project Structure

`scripts/convert-claude.py` remains the converter; `scripts/claude-model-map.yaml` holds mapping data, and `scripts/tests/test_convert_claude.py` owns CLI scenarios. Generated files remain in `.codex/agents/` and `.agents/skills/`; this feature directory holds plan, research, data model, CLI contract, quickstart, checklist, and tasks.

## Design

### Mapping and rendering

Load `scripts/claude-model-map.yaml` relative to the script before rendering any agent; validate its entire nested model/effort mapping, including unused entries. Each target contains exactly `model` and `model_reasoning_effort` as nonempty strings, all mapping keys are nonempty strings, and malformed structures, duplicate keys, unknown target fields, or unavailable source pairs are file-specific errors.

Emit the mapped target model and effort in every agent, preserving current instructions, identity, reviewer restrictions, and unsupported-tool reporting. Require agent source model and effort strings, and use line-delimited frontmatter so embedded `---` inside YAML strings cannot terminate the header.

Preserve ordinary filesystem paths while rewriting skill invocations; a reported existing `/dev/null` corruption requires a narrow regression and correction before generated definitions are committed. Do not add a Markdown parser or change unrelated conversion rules.

### Inventory and preflight

Require both Claude source roots as real directories; enumerate immediate agent Markdown files and immediate source skill directories with a present `SKILL.md`. A directory without that entry is not a skill and can cause its old destination to be deleted; a present but malformed entry is an error.

Validate selected source entries, their bundled resources, and ancestors without following symlinks, including dangling entry links. Render desired outputs, then inventory immediate destination agent TOML files and immediate skill directories containing `SKILL.md`; stale agent paths become file deletions and stale skill directories become tree deletions, including Codex-only definitions.

Validate output roots, ancestors, target file types, source resources, and complete stale skill trees before mutation; reject dangling/ancestor links and file/directory conflicts. Existing empty source roots yield empty desired sets, absent source roots are errors, and unrelated files plus extra resources in retained skill directories remain untouched.

### Application and reports

Compute created/updated/unchanged outputs and stale deletion targets in deterministic path order; dry-run performs the same full preflight and only reports the operation set. Apply changed files with the existing same-directory temporary-file, flush, fsync, and replace sequence, then remove stale agent files and stale skill trees without following links.

Print the existing unsupported warnings and operation reports, adding `deleted <relative-path>` once per stale definition; print updates before deletions and sort paths within each group. On validation failure change nothing; on later filesystem failure return nonzero with its path, without claiming rollback or success.

## Verification

Use the existing subprocess test fixture with a copied mapping file and inline scenario data; assert observable TOML, YAML, reports, exit status, bytes, timestamps, directories, and link targets. New/touched tests use one simple assertion each, no helpers inside test classes, no mocks, and an explicit `os.utime` timestamp sentinel rather than sleeps.

Run `uv run --with pyyaml --with tomli python -m unittest discover -s scripts/tests` for each increment, capturing red then green results; run the same command with `--python /usr/bin/python3` before delivery. Product engineer owns `allTests`, `koverVerify`, Android E2E, iOS E2E, clean-branch checks, and final evidence as defined in [quickstart.md](quickstart.md).
