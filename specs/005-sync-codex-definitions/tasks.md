# Tasks: Synchronize Codex definitions

**Input**: [spec.md](spec.md), [plan.md](plan.md), research.md, data-model.md, contracts/cli.md, and quickstart.md.

**Execution**: Product engineer dispatches one coder per task after solution analysis; each coder owns only the named files and commits its task. Tests precede production edits, and task completion requires captured command output.

## Phase 1: Setup

The feature worktree and existing converter CLI suite are present; no initialization task is needed. Before implementation, solution reviewer runs speckit-analyze and evaluates checklists/synchronization.md as the reviewer-owned requirements gate.

## Phase 2: Foundation

No new dependency, module, or standalone foundation is required. Mapping validation is part of T001; filesystem preflight and deletion share one operation owner in T002.

## Phase 3: User Story 1 — Select mapped models

**Goal**: Every generated agent receives the configured model and effort; mapping edits require no script edit.

- [ ] T001 [US1] Add mapping CLI tests first in `scripts/tests/test_convert_claude.py`, then add `scripts/claude-model-map.yaml` and implement validated file-driven model selection in `scripts/convert-claude.py`; cover FR-001, FR-002, and retained FR-007 behavior. Prove red then green with `uv run --with pyyaml --with tomli python -m unittest discover -s scripts/tests` and finish with `uv run --python /usr/bin/python3 --with pyyaml --with tomli python -m unittest discover -s scripts/tests`.

Copy the mapping into isolated fixture projects and replace the inheritance expectation with explicit literal results for all three accepted pairs plus an edited mapping. Cover missing/malformed files, duplicate keys at each level, invalid nested shapes and field types, unknown target fields, unsupported source pairs, and execution from another directory; assert validation leaves existing output state unchanged.

**Independent proof**: The CLI suite parses generated models and efforts, accepts edited valid data, rejects invalid mappings before mutation, and retains reviewer/metadata/resource checks.

## Phase 4: User Story 2 — Remove deleted definitions

**Goal**: Remove stale definitions within the accepted boundaries while preserving unrelated content.

- [ ] T002 [US2] Add deletion and full-preflight CLI tests first in `scripts/tests/test_convert_claude.py`, then implement destination inventory, safe operation planning, deletion, and reports in `scripts/convert-claude.py`; this task also owns User Story 3 and covers FR-003–FR-007 plus FR-002 failure-before-mutation integration. Prove red then green with `uv run --with pyyaml --with tomli python -m unittest discover -s scripts/tests` and finish with `uv run --python /usr/bin/python3 --with pyyaml --with tomli python -m unittest discover -s scripts/tests`.

Cover removed and renamed agents/skills, removal of only a source SKILL.md with its directory left behind, Codex-only definitions, stale skill resources, empty versus absent source roots, unrelated paths, and extra resources inside retained skills. Replace the stale-definition-preservation test with the new deletion contract, and keep preserved conversion behavior covered.

Repair strict line-delimited frontmatter and validate source roots/entries/resources, complete stale trees, destination ancestors, dangling links, duplicate/unsafe names, wrong metadata types, and file/directory conflicts before all mutation. Include invalid input after earlier valid output candidates, errors with pending deletions, and both normal and dry-run cases; compare complete before/after state, including bytes, timestamps, directory existence, link values, and external link targets.

Add a regression for the existing source shell path `/dev/null`, which the broad skill-invocation rewrite currently corrupts, and make the narrow correction needed to preserve it under FR-007. Keep valid skill rewrites covered; do not introduce a general Markdown parser or expand this into unrelated text-conversion changes.

**Independent proof**: The CLI suite inspects destination state after conversion, deletion, and rename, proving stale removal and unrelated-content preservation.

## Phase 5: User Story 3 — Preview and validate changes

T002 owns this story because preflight and deletion must ship as one safe transaction boundary; no separate task edits the same files. Its scenarios cover dry-run immutability with updates and deletions pending, deterministic reports, unchanged timestamps using `os.utime` sentinels, valid embedded delimiter text, and invalid-input nonzero exits before mutation.

**Independent proof**: Run the same CLI suite and inspect preview/status and failure-state cases separately; changed files use atomic replacement, all updates precede deletion, and later filesystem failures remain path-specific nonzero errors. Do not add mocks or sleep-based synchronization to inspect private call order; use observable output/state and existing atomic-write behavior.

## Phase 6: Generated output

- [ ] T003 Generate and stage current definitions in `.codex/agents/` and `.agents/skills/` using `uv run --with pyyaml python scripts/convert-claude.py` after T001 and T002; this satisfies the generated-artifact part of FR-008. Prove the output with `uv run --with pyyaml --with tomli python -m unittest discover -s scripts/tests` and `uv run --with pyyaml python scripts/convert-claude.py --dry-run`, requiring only unchanged paths plus the existing reviewer warning in the final preview.

Generated artifacts are exempt from tests-first under project conventions; their behavior is already tested in T001/T002, so no new test mirrors generated text. Commit generated files without editing Claude definitions, global configuration, prior feature records, or original-checkout user changes.

## Dependencies and delivery

T001 → T002 → T003 is mandatory because the first two share converter/test files and output generation needs both; no task qualifies for `[P]`. US1 is the first useful increment, then US2 and US3 ship together, and the final generated state is ready for convergence review.

After T003, product engineer owns speckit-converge, task-scoped repairs until Converged, and final gate evidence; this orchestration is not a coder task and must not be marked complete in advance. FR-008 and SC-004 additionally require recorded output from the gradle-run-wrapped `./gradlew allTests` and `./gradlew koverVerify`, sequential `./scripts/android-e2e-test.sh` and `./scripts/ios-e2e.sh`, then `git status --porcelain`, `git log --oneline`, and branch-diff review after final evidence is committed.

## Requirement coverage

| Requirement | Task and proof |
|---|---|
| FR-001–FR-002; SC-001 | T001 mapping CLI cases; T002 adds invalid-mapping-with-pending-deletion immutability. |
| FR-003–FR-004; SC-002 | T002 deletion, rename, empty-root, and preservation CLI cases. |
| FR-005–FR-006; SC-003 | T002 path safety, complete-state, lifecycle, and preview CLI cases. |
| FR-007 | T001 and T002 retain conversion CLI cases, including valid formats, instructions/resources, and reviewer restrictions. |
| FR-008; SC-004 | T003 generation command and repeat preview; product engineer stage transcript, gate outputs, and clean committed branch evidence. |
