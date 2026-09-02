# Feature Specification: Testable Root Child Factory

**Feature Branch**: `spec-kit-adoption`

**Created**: 2026-09-02

**Status**: Draft

**Input**: User description: "Make DefaultRootChildFactory's two config branches unit-testable in commonTest."

## Clarifications

### Session 2026-09-02

- Q: When a root destination has no builder behind it, is that a compile error or a run-time
  failure? → A: A run-time failure from the registry itself, naming the configuration. Settled
  after two wrong turns. `/speckit-analyze` first argued Principle VI blesses the existing `when`
  because "each branch holds distinct logic" — true of the old code, but moving that logic into
  builders empties the branches, and VI calls a `when` wrong "where it only picks a collaborator
  behind a shared interface". Giving each builder its own type name dodged VI's shared-type clause
  and hit that one instead, which the constitution names a workaround. The registry is the
  compliant design: one `RootChildBuilder`, destinations registered into a keyed collection, no
  branch at all. Principle II is satisfied because the caller writes no check — the collection
  fails on its own and its message names the missing key.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - A navigation branch breaks the build, not the device (Priority: P1)

A maintainer changes how a root child is built. Today the only thing that reports a broken branch
is an end-to-end run on an emulator or a simulator, which takes minutes and needs hardware. The
maintainer wants a test in `commonTest` that fails on the branch they broke, in seconds, on any
machine.

**Why this priority**: Principle VIII requires every behaviour change to arrive with a test that
fails without it. Root navigation is the one place in `shared` where that is impossible today, so
`specs/001-constitution-actualization` had to leave task T060 open. This story closes the only
admitted gap in the constitution's own actualization.

**Independent Test**: Run the shared module's common tests on a machine with no emulator, no
simulator, and no device attached. Both branches are exercised and reported on.

**Acceptance Scenarios**:

1. **Given** the main-menu configuration, **When** the root child is requested, **Then** a main-menu
   child is returned carrying both the menu and the code-display component.
2. **Given** the add-manually configuration, **When** the root child is requested, **Then** an
   add-manually child is returned.
3. **Given** a branch is changed to return the wrong child, **When** the shared common tests run,
   **Then** they fail and name that branch.

---

### Edge Cases

- What happens to the two end-to-end suites that cover these branches today? They must keep
  passing unchanged; this feature changes construction, never behaviour.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: Each root destination MUST be constructible in a test without building the whole
  application dependency graph.
  *Verified by*: a test in the shared module's common test source set that constructs each
  destination and asserts on what is returned.
- **FR-002**: Each root destination MUST be constructible without a device, an emulator, a
  simulator, a network, or a database file.
  *Verified by*: `./gradlew :shared:jvmTest` passing with no emulator or simulator running.
- **FR-003**: The construct that produces a destination MUST NOT branch over configuration types.
  *Verified by*: review against Principle VI's named check — the factory holds no `when`, and
  adding a destination touches only that destination and the single place it registers.
- **FR-004**: A request for an unregistered destination MUST fail immediately, and the failure MUST
  name the destination.
  *Verified by*: a test that asks an empty registry for a destination and asserts the failure
  message contains its name.
- **FR-005**: Observable application behaviour MUST NOT change.
  *Verified by*: `./scripts/android-e2e-test.sh` and `./scripts/ios-e2e.sh` passing unchanged.
- **FR-006**: The change MUST NOT widen visibility beyond what another module calls.
  *Verified by*: review against Principle III's named check — removing `public` from any
  declaration the change adds breaks another module, or the declaration is not public.
- **FR-007**: The new test MUST fail against the current code and pass against the changed code.
  *Verified by*: running the test on both, per Principle VIII's named check.

### Key Entities

- **Root destination**: one screen or flow reachable from the application root. Two exist today:
  the main menu and the add-manually flow.
- **Destination configuration**: the value that names which destination is wanted.
- **Root child**: what the application root receives once a destination is built.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Both root destinations are covered by tests that run with no device, emulator, or
  simulator attached.
- **SC-002**: The shared module's common test suite completes in under 30 seconds on a developer
  machine.
- **SC-003**: Adding a root destination edits no construct that selects between destinations.
- **SC-004**: The work deferred as task T060 in `specs/001-constitution-actualization` is
  delivered, evidenced by the test named in FR-001. That feature's own record stays unedited.
- **SC-005**: Both end-to-end suites pass with no edit to either suite.

## Assumptions

- The maintainer, not an end user, is the actor. This feature changes internal quality, so its
  value is measured in what a maintainer can prove and how fast, not in what an app user sees.
- Root destinations are a kind that grows — the app has two and the roadmap adds screens — so
  Principle VI reaches them and requires a collection rather than parameters a branch selects
  between. Two earlier assumptions here were wrong and are recorded in Clarifications.
- Scope is the `shared` module. No feature module, no platform source set, and no build logic
  changes.
- The existing end-to-end coverage of both branches is adequate as the behaviour safety net while
  construction is rearranged.
- `specs/001-constitution-actualization` stays untouched. Under the project's Flow-Forward model a
  completed feature directory is an immutable record, so T060 is closed by this feature, not by
  editing that one.
