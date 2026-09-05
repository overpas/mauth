# Feature Specification: Convert Claude definitions to Codex

**Feature Branch**: `004-convert-claude-agents`

**Created**: 2026-09-05

**Status**: Clarified

**Input**: Implement the supplied conversion plan for this repository's Claude agents and skills.

## User Scenarios & Testing

### User Story 1 - Convert project definitions (Priority: P1)

A maintainer converts all project agents and skills for use in Codex, with their instructions and resources intact. This supplies the project roles and workflows in the target tool.

**Independent Test**: Run the CLI tests with isolated copies of the current source definitions.

**Acceptance Scenarios**:

1. Given the project definitions, when conversion runs, each agent and skill has a valid target file with its original identity and converted instructions.
2. Given role links and skill invocations, when conversion runs, generated references use Codex conventions and resolve to the generated roles.
3. Given the solution reviewer, when conversion runs, its target declares a read-only sandbox and preserves its no-edit instructions.

### User Story 2 - Repeat or preview conversion (Priority: P2)

A maintainer previews conversion and repeats it after a source change. The result is predictable and preserves files outside the conversion.

**Independent Test**: Run CLI tests for dry runs, repeat runs, changed sources, and unrelated output files.

**Acceptance Scenarios**:

1. Given existing outputs, when a dry run executes from another directory, it lists planned changes and writes nothing.
2. Given a changed source, when conversion runs, the matching output is replaced without confirmation; identical outputs retain their timestamps.
3. Given unrelated or stale outputs, when conversion runs, those files remain unchanged.

### User Story 3 - Reject unsafe or unsupported input (Priority: P1)

A maintainer receives a file-specific error before any output is changed when input cannot be converted safely. Unsupported restrictions cannot disappear silently.

**Independent Test**: Run CLI tests with invalid frontmatter, unsupported behavior, duplicate names, unsafe paths, and symlinks.

**Acceptance Scenarios**:

1. Given invalid input after valid input in discovery order, when conversion runs, it exits nonzero and changes no output.
2. Given an output symlink or a symlink in its parent path, when conversion runs, it rejects that destination and preserves its target.
3. Given the current reviewer tool allowlist, when conversion runs, it reports the lack of an exact mapping while applying the required sandbox restriction.

### Edge Cases

- Empty or malformed frontmatter, duplicate mapping keys or names, missing identity fields, unsafe names, and unsupported behavioral values cause file-specific errors.
- Bundled binary resources stay byte-for-byte intact; text resources retain their content apart from required reference conversions.
- A file where a destination directory is needed, or a directory where a file is needed, fails validation before writes.
- All inputs are validated and outputs rendered before writes; each changed file is replaced atomically, with no whole-run rollback guarantee for later operating-system failures.

## Requirements

### Functional Requirements

- **FR-001**: Discover every agent file and skill directory under the project Claude definitions, preserve bundled resources, and generate valid target definitions with names and descriptions intact. Verify with the CLI suite.
- **FR-002**: Preserve agent bodies as developer instructions, map reasoning effort, omit explicit model selection, and enforce the solution reviewer's read-only sandbox with its no-edit body intact. Report the current reviewer allowlist as unsupported for exact mapping, and reject any other unsupported behavioral metadata; verify with the CLI suite.
- **FR-003**: Preserve skill names, descriptions, compatibility, and metadata; remove only invocation fields whose values match target defaults, and preserve argument guidance in the body. Verify with the CLI suite.
- **FR-004**: Convert skill invocations including hook examples, replace argument placeholders with invocation-input guidance, rewrite role links to generated target files with instructions to adopt their developer instructions, and replace the Claude tasks UI guidance with Codex agent-thread guidance. Verify with the CLI suite.
- **FR-005**: Resolve the project from the converter location, provide help and an immutable dry run, and produce deterministic created, updated, unchanged, and unsupported reports. Verify with the CLI suite from a different working directory.
- **FR-006**: Validate all sources and destinations before writes; reject malformed frontmatter, duplicate names, unsafe paths, and symlink destinations, with file-specific nonzero failures. Verify with invalid-input CLI tests that compare the complete output state before and after failure.
- **FR-007**: Replace matching changed files atomically without confirmation, leave identical files untouched, preserve unrelated files, and retain stale outputs. Verify with repeat-run and overwrite CLI tests.
- **FR-008**: Deliver a converter and tests; leave Claude definitions, global settings, and existing project instructions unchanged, and require no config registration. Verify with CLI source-preservation assertions and `git diff main -- .claude AGENTS.md CLAUDE.md .codex/config.toml`.
- **FR-009**: Follow all eight Spec Kit stages, stage new files, and deliver a clean committed unmerged branch. Verify stage execution in the transcript, `git status --porcelain`, and `git log main..HEAD`; run and report `allTests`, `koverVerify`, Android E2E, and iOS E2E sequentially with the Gradle wrapper for Gradle commands.

### Key Entities

- **Source definition**: An agent or skill identity, metadata, body, and any bundled resources.
- **Output file**: A validated target path and rendered content with a created, updated, or unchanged status.

## Success Criteria

- **SC-001**: Every source agent and skill has a parseable output and all bundled resources are accounted for; the CLI suite proves this.
- **SC-002**: Repeat conversion produces no content or timestamp changes for identical files; the CLI suite proves this.
- **SC-003**: Every tested invalid input fails before output changes, and every preview leaves its project copy unchanged; the CLI suite proves this.
- **SC-004**: All required verification commands have recorded results, and the final branch is clean and unmerged.

## Assumptions

- The supplied plan resolves the product choices; clarification finds no critical open question, and no external hooks are configured.
- The checkout contains 7 agents and 14 skill directories, rather than the plan's stated 15 skills; discovery converts all present definitions without a fixed count.
- The implementation uses Python 3.9 or later with PyYAML, and tests use tomli for Python 3.9; the architect must justify these dependencies in the plan.
- Generated files are validated in temporary project copies; the deliverable is the converter, its tests, and feature records, not generated files in the live checkout.
