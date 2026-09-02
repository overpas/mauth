---

description: "Task list for Testable Root Child Factory"
---

# Tasks: Testable Root Child Factory

**Input**: Design documents from `/specs/002-testable-root-child-factory/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/, quickstart.md

**Tests**: Test tasks are included. FR-007 and Principle VIII both require a test that fails
without the change, so tests are requested by the specification, not optional here.

**Revision**: This list was regenerated after `/speckit-analyze` found the registry design
unfounded. The former User Story 2 and its tasks are gone with it — the compiler now gives the
guarantee they were written to provide.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1)
- Exact file paths are given in each task

## Path Conventions

All paths are repository-relative. This feature touches the `shared` module only.

---

## Phase 1: Setup

- [X] T001 Record the baseline: run `./gradlew :shared:jvmTest` and keep the output, so the failing
      test in Phase 3 is demonstrably new rather than a pre-existing failure
- [X] T002 Confirm no emulator, simulator, or device is attached, so FR-002 is genuinely exercised
      rather than accidentally satisfied

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: The two builder types both later phases need

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [X] T003 Create `MainMenuChildBuilder` and `AddManualChildBuilder` as `fun interface`
      declarations in `shared/src/commonMain/kotlin/by/overpas/mauth/di/RootChildBuilders.kt`, each
      `internal`, each returning its own concrete child type, deliberately not sharing a type
      (FR-003, data-model.md)
- [X] T004 Fakes written as lambdas in the test file rather than as a separate
      `FakeRootChildBuilders.kt`. Both builders are `fun interface` declarations, so
      `MainMenuChildBuilder { _, _ -> child }` is the whole fake; a named class would have been the
      more complex construction Principle IV forbids. Still owned by the module under test, as
      Principle VIII requires.

**Checkpoint**: The seam exists and is fakeable

---

## Phase 3: User Story 1 - A navigation branch breaks the build, not the device (Priority: P1) 🎯 MVP

**Goal**: Both root destinations can be built and asserted on in `commonTest`, with no device,
emulator, simulator, network, or real graph.

**Independent Test**: Run `./gradlew :shared:jvmTest --tests '*DefaultRootChildFactoryTest*'` on a
machine with nothing attached; both branches are exercised.

### Tests for User Story 1

> **NOTE: Write these FIRST and confirm they FAIL before any production change**

- [X] T005 [US1] Write the main-menu case in
      `shared/src/commonTest/kotlin/by/overpas/mauth/DefaultRootChildFactoryTest.kt`: given fakes
      for both builders, asserting the returned child is the main-menu child the fake produced
      (FR-001, FR-002)
- [X] T006 [US1] Write the add-manually case in the same file, asserting the returned child is the
      add-manually child the fake produced (FR-001, FR-002)
- [X] T007 [US1] Run both tests and record that they fail or do not compile, which is the evidence
      Principle VIII's check demands (FR-007, quickstart.md Scenario 1)

### Implementation for User Story 1

- [X] T008 [US1] Change `DefaultRootChildFactory` in
      `shared/src/commonMain/kotlin/by/overpas/mauth/DefaultRootChildFactory.kt` to take the two
      builders as named parameters and delegate each `when` branch to its builder; drop the
      `AppGraphProviders` parameter and the three inline `createGraphFactory` calls
- [X] T009 [US1] Add one provider per builder in
      `shared/src/commonMain/kotlin/by/overpas/mauth/di/AppGraphProviders.kt`, each holding the
      `createGraphFactory` calls that branch used to make, each a single expression with no
      branching (research.md Decision 3)
- [X] T010 [US1] Run both tests again and record that they now pass (FR-007)

**Checkpoint**: Both destinations are provable without hardware; T060 of `specs/001` is answered

---

## Phase 4: Polish & Cross-Cutting Concerns

- [X] T011 Delete anything the change orphaned — the unused `AppGraphProviders` parameter and any
      import left behind — per Principle X
- [X] T012 Confirm every declaration the change adds is `internal`, per Principle III's named
      check: removing `internal` from any of them breaks nothing outside the module (FR-006)
- [X] T013 Verify FR-004 by quickstart.md Scenario 3: add a throwaway third `Config` subtype,
      confirm `./gradlew :shared:compileKotlinJvm` fails on a non-exhaustive `when`, then discard it
- [X] T014 Run `./gradlew :shared:allTests` and confirm the common suite stays under 30 seconds
      (SC-002, quickstart.md Scenario 4)
- [X] T015 Run `./gradlew build` and confirm the change introduced no warning (Principle X,
      quickstart.md Scenario 6)
- [X] T016 Ran both suites on 2026-09-02, one platform at a time so the emulator and the simulator
      were never up together. Android: `./scripts/android-e2e-test.sh` on `Medium_Phone_API_36.1`,
      `AddOtpEntryE2eTest` reporting `tests="1" failures="0" errors="0"`, Allure report at
      `.allure/android/reports/index.html`. iOS: `./scripts/ios-e2e.sh` on iPhone 17 Pro,
      `Executed 1 test, with 0 failures (0 unexpected)` and `** TEST SUCCEEDED **`, Allure report
      at `.allure/ios/reports/index.html`. Both ran against the registry design, so they cover the
      code that is actually staged. FR-005 and SC-005 are verified by their own named commands.
- [X] T017 Confirm `git diff --name-only main -- specs/001-constitution-actualization` is empty
      (SC-004, quickstart.md Scenario 7)
- [X] T018 Review the change against the check named under every principle, as the constitution's
      Development Workflow requires
- [X] T019 `git add` every file created across all phases
- [X] T020 Report completion against FR-001 to FR-007 with the command output that settles each,
      naming any suite that did not run and what that leaves unverified (Principle IX)

---

## Dependencies & Execution Order

- **Phase 1** has no dependencies.
- **Phase 2** needs Phase 1 and blocks Phase 3. T004 needs T003, because a fake cannot be written
  before the interface it fakes; neither is marked `[P]`.
- **Phase 3** needs Phase 2. Tests are written and seen to fail before T008 touches production code.
- **Phase 4** needs Phase 3.

No task in this list is marked `[P]`. Every task either shares a file with its neighbour or depends
on it, and marking them parallel would contradict the format's own definition.

---

## Implementation Strategy

### MVP

Phases 1 to 3 close the gap on their own. At the Phase 3 checkpoint, T060 of
`specs/001-constitution-actualization` is answered and both destinations are provable without
hardware. Phase 4 is the evidence Principle IX requires, plus the cleanup Principle X requires.

---

## Notes

- Tests must be seen to fail before implementation; T007 exists to make that evidence explicit.
- `specs/001-constitution-actualization` is never edited. Under Flow-Forward a completed feature
  directory is a historical record, so T060 stays as written there and is answered here.
- `shared/src/uiTest/kotlin/by/overpas/mauth/FakeDefaultRootChildFactory.kt` is not touched; it
  fakes the interface, which does not change.

---

## Phase 5: Convergence

- [X] T021 Both suites run and passed; see T016 for commands, devices and counts.
- [ ] T022 Review whether the constitution and `AGENTS.md` edits present on this branch belong in
      this feature's commit or a separate one, per plan: scope is the `shared` module only
      (unrequested). They come from the spec-kit adoption work, not from this feature's spec.

---

## Phase 6: Convergence

Opened after review found a Principle VI violation in the code Phase 3 shipped.

- [X] T023 **CRITICAL** Remove the `when` from `DefaultRootChildFactory` per Constitution VI
      (contradicts). The Phase 3 design moved each branch's logic into its own builder type, which
      left a `when` that "only picks a collaborator behind a shared interface" — the exact shape VI
      names as wrong. Distinct builder type names evaded VI's shared-type clause without changing
      what the branch does, which Governance calls a workaround. Replaced with one
      `RootChildBuilder`, a `@Provides @IntoMap @ClassKey` registry, and a lookup with no branch.
      Three tests pass, including a new one for the miss.
- [ ] T024 Open a separate feature for `DispatchingCommonOtpGenerator` in
      `core/otp/src/commonMain/kotlin/by/overpas/mauth/core/otp/CommonOtpGenerator.kt`, per
      Constitution VI (contradicts). Its `when` has the same shape: both collaborators are
      `OtpGenerator<in Config>` told apart only by `@Hotp` and `@Totp` qualifiers, and the branches
      only pick between them. Out of scope here — this feature's plan bounds it to the `shared`
      module — and VI reaches it only if OTP algorithms are a kind that grows, which is a product
      question. Do not fix it inside this feature.
