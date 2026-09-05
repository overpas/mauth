# Tasks: Convert Claude definitions to Codex

**Input**: [spec.md](spec.md), [plan.md](plan.md), [research.md](research.md), [data-model.md](data-model.md), and [CLI contract](contracts/cli.md).

**Tests**: Write each task's CLI tests first, run them to show failure, then implement and rerun the full suite. Assign one coder per task and commit the completed task before the next coder starts.

## Phase 1: Setup and Phase 2: Foundation

The existing `scripts/` directory and design artifacts supply the required structure; no independent setup or framework task is needed. T001 creates the CLI and test file, and subsequent tasks extend those same files serially.

## User stories

### Phase 3: User Story 1 — Convert project definitions (P1)

**Goal**: Produce parseable Codex definitions from all current agents and skills, including resources and rewritten instructions. **Independent check**: The CLI suite parses temporary outputs and compares identity, metadata, instruction fragments, resources, links, inherited models, and reviewer restrictions.

- [X] T001 [US1] Write failing conversion tests in `scripts/tests/test_convert_claude.py`, then create `scripts/convert-claude.py` with discovery, safe frontmatter parsing, target rendering, body/resource reference conversion, reviewer restriction and unsupported-allowlist reporting, and source preservation; cover all current definitions plus quoted and multiline content, binary resources, role adoption, external skill references, dynamic hook examples, and argument guidance (FR-001–FR-004, FR-008, SC-001). Prove with `uv run --with pyyaml --with tomli python -m unittest discover -s scripts/tests` before and after implementation.

### Phase 4: User Story 3 — Reject unsafe or unsupported input (P1)

**Goal**: Fail before writes for invalid inputs or unsafe destination paths. **Independent check**: Invalid CLI cases return nonzero with source-specific diagnostics and preserve captured complete output state.

- [X] T002 [US3] First add failing safety tests in `scripts/tests/test_convert_claude.py`, then complete pre-write validation in `scripts/convert-claude.py` for malformed or missing frontmatter, duplicate YAML keys and names, missing fields or wrong types, unsupported fields and changed defaults/allowlists, unsafe names, source/destination/ancestor/dangling symlinks, output collisions, and file/directory conflicts; place invalid input after valid input and verify no writes in normal and dry-run modes (FR-002, FR-003, FR-006, SC-003). Prove with `uv run --with pyyaml --with tomli python -m unittest discover -s scripts/tests` before and after implementation.

### Phase 5: User Story 2 — Repeat or preview conversion (P2)

**Goal**: Provide deterministic help, dry runs, repeat conversion, and safe overwrite behavior. **Independent check**: CLI tests run copied scripts from another directory and inspect reports, bytes, timestamps, unrelated files, and stale outputs.

- [X] T003 [US2] First add failing lifecycle tests in `scripts/tests/test_convert_claude.py`, then complete `--help`, `--dry-run`, script-location root discovery, deterministic created/updated/unchanged/unsupported reports, byte comparison, unchanged timestamps, same-directory atomic replacement, and preservation of unrelated/stale outputs in `scripts/convert-claude.py`; verify changed sources overwrite matching files without input and dry runs preserve the entire project copy (FR-005, FR-007, FR-008, SC-002, SC-003). Prove with `uv run --with pyyaml --with tomli python -m unittest discover -s scripts/tests` before and after implementation, and inspect the replacement operation for per-file atomicity.

## Final phase: Verification and delivery

- [X] T004 Record actual converter and constitution gate results in `specs/004-convert-claude-agents/verification.md`, including commands, outcomes, failures or suites that did not run, stage evidence references, protected-path checks, and final committed branch state (FR-009, SC-004). Prove with the CLI suite, `./gradlew allTests`, `./gradlew koverVerify`, `./scripts/android-e2e-test.sh`, `./scripts/ios-e2e.sh`, `git diff main -- .claude AGENTS.md CLAUDE.md .codex/config.toml`, `git status --porcelain`, and `git log main..HEAD --oneline`; use the `gradle-run` wrapper for Gradle and run device suites sequentially.

The product engineer may run the required platform gates during independent implementation work and supply their actual outputs to T004's coder. The product engineer remains responsible for the analyze stage, implementation dispatch, repeated converge review, staging, commits, and the final clean unmerged branch.

## Dependencies and implementation strategy

The dependency graph is `T001 → T002 → T003 → T004`; no task has `[P]` because all implementation stories own the same CLI and tests, and final evidence depends on their completion. Platform gate preparation is independent orchestration work, while device suites themselves must remain sequential.

US1 is the first useful increment, and US3 adds the required invalid-input boundary before US2 completes repeat-run delivery. Every test uses the public CLI and isolated temporary files; keep scenario data inline, use one assertion per test, write no helper methods in test classes, and add no code comments.

| Requirements | Tasks |
| --- | --- |
| FR-001–FR-004, SC-001 | T001, with invalid-value coverage in T002 |
| FR-005–FR-007, SC-002–SC-003 | T002, T003 |
| FR-008 | T001, T003, protected-path evidence in T004 |
| FR-009, SC-004 | T004 and product-engineer workflow orchestration |

## Phase 6: Convergence

Converged after implementation review. Converter, tests, safety checks, lifecycle behavior, and evidence are present; incomplete device suites are recorded in verification.md.

## Phase 7: Convergence

Converged after the final metadata validation repair. The CLI suite passes all 25 tests and the branch remains clean and unmerged.
