# Feature Specification: Self-Registering OTP Generators

**Feature Branch**: `spec-kit-adoption`

**Created**: 2026-09-02

**Status**: Draft

**Input**: User description: "Remove the configuration branch from the OTP code dispatcher so a new OTP algorithm registers itself instead of editing a when."

## Clarifications

### Session 2026-09-03

- Q: When no generator is registered for a stored entry, how much of that entry's settings should
  the failure message contain? → A: The full configuration, not only its type. `Secret` already
  prints as `Secret(redacted)`, so the secret cannot reach the message.
- Follow-up, same day: the answer above became FR-003, which was then **withdrawn**. `AGENTS.md`
  forbids asserting an exception message, so nothing could verify it. The message still carries the
  configuration — the decision stands as an implementation choice — but it is no longer a
  requirement, because Principle IX does not allow one that names no command. FR-009 survives, and
  moved to `SecretTest`, where redaction is owned.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - A new algorithm joins without touching the dispatcher (Priority: P1)

A maintainer adds a third one-time-password algorithm. They want to declare the new algorithm and
register it, and have the code that routes a stored entry to its algorithm keep working untouched.

**Why this priority**: Principle VI requires a construct to absorb the Nth collaborator of a kind
without being edited, and states that collaborators sharing a type must arrive as one collection
rather than as parameters a branch selects between. The dispatcher is the one place in `core:otp`
that breaks this, and a third algorithm is expected.

**Independent Test**: Register a third algorithm in a scratch branch and confirm the routing
construct is absent from the list of edited files.

**Acceptance Scenarios**:

1. **Given** a counter-based configuration, **When** a code is requested, **Then** the counter-based
   algorithm produces it and the result is identical to today's.
2. **Given** a time-based configuration, **When** a code is requested, **Then** the time-based
   algorithm produces it and the result is identical to today's.
3. **Given** a third algorithm is registered, **When** a code is requested for it, **Then** it is
   produced without the routing construct having been edited.

---

### User Story 2 - A routing mistake is caught, not hidden (Priority: P2)

A maintainer declares a configuration but forgets to register an algorithm for it. They want the
failure to say which configuration has no algorithm, rather than a wrong code or a silent blank.

**Why this priority**: A code is a security-relevant value. Producing the wrong one, or none,
without saying so is worse than failing. It ranks below P1 because the mistake is a wiring error
during development, not a path a user reaches.

**Independent Test**: Ask an empty registry for a code and read the failure message.

**Acceptance Scenarios**:

1. **Given** a configuration with no registered algorithm, **When** a code is requested, **Then**
   the request fails rather than returning a blank or placeholder code.

---

### Edge Cases

- What happens when two algorithms claim the same configuration? The registration mechanism must
  reject it rather than silently pick one.
- What happens to codes already stored on a device? Nothing — this feature changes how an algorithm
  is reached, never how a code is computed.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The construct that routes a configuration to its algorithm MUST NOT branch over
  configuration types.
  *Verified by*: review against Principle VI's named check, and no `when` over `OtpConfig`
  remaining in `core/otp`.
- **FR-002**: An algorithm MUST join the routing collection by registering itself, so adding one
  edits only that algorithm and its single registration point.
  *Verified by*: adding a third algorithm in a scratch branch and confirming the routing construct
  is absent from `git diff --name-only`.
- **FR-003**: *Withdrawn.* It required the failure message to carry the whole configuration.
  `AGENTS.md` forbids asserting an exception message, so no command could verify it, and Principle
  IX forbids a requirement that names no command. The implementation still interpolates the
  configuration; that is now an implementation choice, not a requirement. Numbering is left in
  place so FR-004 onward keep their identity.
- **FR-009**: The failure message MUST NOT contain the secret.
  *Verified by*: `./gradlew :core:otp:jvmTest`. `SecretTest` proves both that `Secret` renders as
  `Secret(redacted)` and that a configuration's own text form carries no secret byte. The failure
  message interpolates the configuration, so redaction at that level is what settles this — the
  concern belongs to `Secret`, not to the dispatcher's test.
- **FR-004**: The codes produced for counter-based and time-based configurations MUST be unchanged.
  *Verified by*: the existing `HotpGeneratorTest` and `TotpGeneratorTest` passing unedited, plus a
  new dispatcher test asserting each configuration reaches its own algorithm.
- **FR-005**: The routing construct MUST be testable without a device, an emulator, or a database.
  *Verified by*: `./gradlew :core:otp:jvmTest` passing with nothing attached.
- **FR-006**: Observable application behaviour MUST NOT change.
  *Verified by*: `./scripts/android-e2e-test.sh` and `./scripts/ios-e2e.sh` passing unedited.
- **FR-007**: The change MUST NOT widen visibility beyond what another module calls.
  *Verified by*: review against Principle III's named check.
- **FR-008**: The new test MUST fail against the current code and pass against the changed code.
  *Verified by*: running it against both, per Principle VIII's named check.

### Key Entities

- **Algorithm**: one way of turning a configuration into a code. Two exist: counter-based and
  time-based.
- **Configuration**: the stored settings that say which algorithm applies and with what parameters.
- **Routing collection**: what maps a configuration to the algorithm that serves it.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Adding an algorithm edits no construct that routes between algorithms.
- **SC-002**: Both existing algorithms are covered by tests that run with no device, emulator, or
  simulator attached, and the `core:otp` suite completes in under 30 seconds.
- **SC-003**: A configuration with no algorithm fails, and no failure anywhere carries the secret.
- **SC-004**: Both end-to-end suites pass with no edit to either.
- **SC-005**: The work deferred as task T024 in `specs/002-testable-root-child-factory` is
  delivered. That feature's own record stays unedited.

## Assumptions

- The maintainer, not an app user, is the actor. This feature changes internal structure, so its
  value is what a maintainer can add without editing shared code.
- One-time-password algorithms are a kind that grows. Confirmed with the project owner: a third
  algorithm such as Steam, mOTP or OCRA is expected, which is what brings Principle VI's opening
  gate — "this rule reaches only a kind that grows" — into force.
- Scope is `core:otp`. Deliberately excluded: the stored-type enumeration, the persistence mapping
  in `core:db`, and the add-manually screen all still enumerate algorithm kinds, so a third
  algorithm will still touch them. This feature does not claim otherwise, and closing that gap is
  a larger change to be specified when an algorithm is actually added.
- The existing end-to-end coverage is the behaviour safety net. It exercises a time-based entry
  only; the counter-based path rests on its unit tests.
