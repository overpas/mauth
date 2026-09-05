# Feature Specification: Synchronize Codex definitions

**Feature Branch**: `005-sync-codex-definitions`

**Created**: 2026-09-05

**Status**: Clarified

**Input**: Implement the accepted model mapping and deletion synchronization plan.

## Clarifications

### Session 2026-09-05

- Q: Should conversion remove every project Codex definition with no Claude counterpart, including Codex-only definitions? A: Mirror Claude, including Codex-only definitions.
- The accepted plan resolves model identities, error handling, deletion boundaries, and delivery; no further product question remains.

## User Scenarios & Testing

### User Story 1 - Select mapped models (Priority: P1)

A maintainer keeps model choices in one editable mapping file and receives the selected Codex model and effort in every generated agent. The current converter omits the model and must now set it explicitly.

**Independent Test**: Run the CLI suite against isolated project copies and parse every generated agent.

**Acceptance Scenarios**:

1. Given opus/high, opus/medium, and sonnet/medium sources, conversion selects gpt-6-astra/high, gpt-6-astra/medium, and gpt-5.6-luna/medium respectively.
2. Given an edited mapping, conversion uses it without a script edit; an invalid or missing mapping or unmapped source pair fails before output changes.

### User Story 2 - Remove deleted definitions (Priority: P1)

A maintainer deletes or renames a Claude agent or skill and conversion removes its old Codex counterpart. Claude is the source of truth, including when a definition was created only in Codex.

**Independent Test**: Convert, remove or rename a source definition, convert again, and inspect the complete destination state.

**Acceptance Scenarios**:

1. Given an absent source agent, conversion deletes its destination TOML file; given an absent source skill, it deletes the corresponding skill directory and resources.
2. Given a renamed source identity, conversion creates the new destination and deletes the old one; Codex-only definitions are removed on the first run.
3. Given unrelated files outside the definition boundaries or extra resources inside a retained skill, conversion preserves them.

### User Story 3 - Preview and validate changes (Priority: P1)

A maintainer can preview updates and deletions and rely on invalid input changing no output. This protects the new deletion boundary while preserving repeat-run behavior.

**Independent Test**: Run normal and dry-run CLI cases with invalid inputs and compare complete filesystem state before and after.

**Acceptance Scenarios**:

1. Given pending changes and deletions, dry run lists them deterministically and changes nothing.
2. Given invalid sources, mappings, or destinations, conversion exits nonzero before updates or deletions.
3. Given existing empty source roots, conversion removes corresponding definitions; missing source roots produce an error instead.
4. Given an unchanged source tree, the next run leaves all retained output bytes and timestamps unchanged.

### Edge Cases

- Malformed existing skill entries or frontmatter, duplicate names or mapping keys, wrong metadata types, unsupported source combinations, and unreadable required inputs fail before mutation.
- Removing a source `SKILL.md` removes the skill identity even if its directory or resources remain; directories without that entry are not source skills.
- Source and affected destination symlinks, including dangling symlinks, ancestor symlinks, and links inside a deleted skill tree, fail before mutation; no link target may be followed for deletion.
- File/directory conflicts fail before mutation, including an existing file where an output directory is required.
- Later operating-system failures return nonzero and report the affected path; completed updates or deletions need not roll back.

## Requirements

### Functional Requirements

- **FR-001**: Store the three accepted mappings in `scripts/claude-model-map.yaml`, keyed by Claude model then effort, with target `model` and `model_reasoning_effort` fields; resolve it from the script location and apply it to all generated agents. Verify with mapping CLI tests from another working directory.
- **FR-002**: Validate the complete mapping and every source pair, rejecting missing or malformed configuration, duplicate keys, invalid field types, and unsupported pairs with file-specific nonzero errors before mutations. Verify with invalid-input CLI tests comparing complete output state.
- **FR-003**: Delete immediate `.codex/agents/*.toml` paths absent from the generated agent set and immediate destination skill directories containing `SKILL.md` whose names are absent from the generated skill set, including bundled resources and Codex-only definitions. Verify with deletion, rename, first-run, and empty-source CLI tests.
- **FR-004**: Preserve unrelated files outside the definition boundaries and extra resources inside retained skills; require no manifest, config registration, or deletion flag. Verify with preservation CLI tests.
- **FR-005**: Validate source roots and all affected output paths before updates or deletions, rejecting unsafe links and path/type conflicts; existing empty roots are valid and missing roots are errors. Verify with path-safety CLI tests for both normal and dry-run modes.
- **FR-006**: Retain help, root discovery, deterministic reports, unchanged timestamps, and atomic changed-file replacement; apply all updates before deletions and report created, updated, unchanged, deleted, and unsupported outcomes. Verify with lifecycle CLI tests, including immutable dry runs and repeat conversion.
- **FR-007**: Retain converted instructions, supported metadata, bundled resources, valid output formats, and reviewer sandbox/no-edit behavior. Verify with the existing conversion CLI suite after replacing obsolete inheritance and stale-definition expectations.
- **FR-008**: Follow all Spec Kit stages, regenerate project definitions, stage intended changes, and deliver a clean committed unmerged branch without absorbing existing user edits or changing prior feature records. Verify transcript stage evidence, `git status --porcelain`, branch commit scope, the CLI suite, and the four constitution gate commands.

### Key Entities

- **Model mapping**: A Claude model/effort pair mapped to an explicit Codex model/effort pair.
- **Synchronization operation**: A validated destination update, unchanged file, or deleted definition with its report status.

## Success Criteria

- **SC-001**: All three configured model choices appear in generated agents, and editing the mapping changes the result without editing code; CLI tests prove this.
- **SC-002**: Successful conversion leaves no stale definitions within the selected boundaries and preserves unrelated content; CLI tests prove this.
- **SC-003**: Every invalid-input and preview case changes no output, and repeat runs preserve timestamps; CLI tests prove this.
- **SC-004**: All workflow stages and verification results have evidence, and the delivered branch is clean and unmerged.

## Assumptions

- Python 3.9+, PyYAML, and test-only tomli remain sufficient; conversion requires no network access.
- Model IDs and medium/high effort support were checked in the local Codex model catalog during planning; model selection applies to agents, while skill invocation behavior remains unchanged.
- The feature starts from the current converter branch because it is not merged into main; current uncommitted project instructions and generated definitions belong to the user and stay in the original checkout.
- Platform gates use the managed Gradle wrapper and sequential device suites, with each device platform shut down and confirmed stopped before the next starts; any failures must be reported truthfully.
