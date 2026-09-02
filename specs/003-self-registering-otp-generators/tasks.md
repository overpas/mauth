---

description: "Task list for Self-Registering OTP Generators"
---

# Tasks: Self-Registering OTP Generators

**Input**: Design documents from `/specs/003-self-registering-otp-generators/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/, quickstart.md

**Tests**: Test tasks are included. FR-008 and Principle VIII both require a test that fails without
the change, so tests are requested by the specification, not optional here. The dispatcher has no
test at all today.

**Organization**: Tasks are grouped by user story so each can be implemented and tested
independently.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies)
- **[Story]**: Which user story this task belongs to (US1, US2)
- Exact file paths are given in each task

## Path Conventions

All paths are repository-relative. This feature touches `core/otp` only.

---

## Phase 1: Setup

- [X] T001 Record the baseline: run `./gradlew :core:otp:jvmTest` and keep the output, so the
      failing test in Phase 3 is demonstrably new rather than a pre-existing failure
- [X] T002 Confirm no emulator, simulator, or device is attached, so FR-005 is genuinely exercised
      rather than accidentally satisfied

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: The one declaration change both stories rest on

**⚠️ CRITICAL**: No user story work can begin until this phase is complete

- [X] T003 Add `fun` to the interface in
      `core/otp/src/commonMain/kotlin/by/overpas/mauth/core/otp/OtpGenerator.kt` so the
      registration adapters can be lambdas (research.md Decision 3). Source-compatible:
      `HotpGenerator` and `TotpGenerator` implement it as classes and are untouched.

**Checkpoint**: Adapters can be written as lambdas

---

## Phase 3: User Story 1 - A new algorithm joins without touching the dispatcher (Priority: P1) 🎯 MVP

**Goal**: The dispatcher holds no branch, and each algorithm is reached through a registration.

**Independent Test**: `./gradlew :core:otp:jvmTest` with nothing attached; each configuration
reaches its own algorithm.

### Tests for User Story 1

> **NOTE: Write these FIRST and confirm they FAIL before any production change**

- [X] T004 [US1] Write the counter-based case in
      `core/otp/src/commonTest/kotlin/by/overpas/mauth/core/otp/CommonOtpGeneratorTest.kt`: given a
      registry holding a fake for `HotpConfig`, the dispatcher returns what that fake produced
      (FR-004, FR-005)
- [X] T005 [US1] Write the time-based case in the same file, asserting the `TotpConfig` entry is
      reached and no other (FR-004, FR-005)
- [X] T006 [US1] Run both and record that they fail or do not compile, which is the evidence
      Principle VIII's check demands (FR-008, quickstart.md Scenario 1)

### Implementation for User Story 1

- [X] T007 [US1] Replace the `when` in
      `core/otp/src/commonMain/kotlin/by/overpas/mauth/core/otp/CommonOtpGenerator.kt` with a
      lookup in an injected `Map<KClass<*>, OtpGenerator<OtpConfig>>`; drop the two
      qualifier-selected constructor parameters (FR-001)
- [X] T008 [US1] Add the two `@Provides @IntoMap @ClassKey` registrations in
      `core/otp/src/commonMain/kotlin/by/overpas/mauth/core/otp/di/OtpBindingContainer.kt`, each
      narrowing with a checked cast and delegating to its typed generator, and change
      `commonOtpGenerator` to take the map (FR-002, research.md Decision 2)
- [X] T009 [US1] Run both tests again and record that they now pass (FR-008)

**Checkpoint**: The dispatcher has no branch; T024 of `specs/002` is answered

---

## Phase 4: User Story 2 - A routing mistake is caught, not hidden (Priority: P2)

**Goal**: A configuration with no registered algorithm fails and names itself.

**Independent Test**: Ask an empty registry for a code and read the message.

### Tests for User Story 2

- [X] T010 [US2] Add the miss case to
      `core/otp/src/commonTest/kotlin/by/overpas/mauth/core/otp/CommonOtpGeneratorTest.kt`: an
      empty registry is asked for a code, and the failure message contains the configuration's
      name (FR-003). Asserting only that something threw does not satisfy FR-003.

**Checkpoint**: A wiring mistake cannot produce a wrong or blank code silently

---

## Phase 5: Polish & Cross-Cutting Concerns

- [X] T011 Delete anything the change orphaned — the two qualifier-selected parameters and any
      import left behind — per Principle X. Keep `@Hotp` and `@Totp`: they still disambiguate the
      typed providers and `TotpGenerator` injects `@Hotp` directly.
- [X] T012 Visibility checked (FR-007). `DispatchingCommonOtpGenerator` stays `internal`.
      `OtpGenerator` stays `public`, and that is deliberate: `/speckit-analyze` finding D1 proposed
      making it `internal`, but it is the return type of public `@Provides` functions in
      `OtpBindingContainer`, which is `@ContributesTo(AppScope::class)` and consumed by `AppGraph`
      in `:shared`. Metro's generated code in another module calls it, which is exactly what
      Principle III's check allows `public` for. No visibility was widened by this change.
- [X] T013 Run `./gradlew :core:otp:jvmTest` and confirm the suite stays under 30 seconds, and that
      `HotpGeneratorTest` and `TotpGeneratorTest` pass unedited (SC-002, FR-004)
- [X] T014 Run `./gradlew :feature:otp:jvmTest`, the nearest consumer of `CommonOtpGenerator`
      (FR-004, quickstart.md Scenario 4)
- [X] T015 Run `./gradlew :androidApp:assembleDebug` and confirm Metro assembles the registry in
      the real graph; if it reports `UP-TO-DATE`, verify outputs are newer than
      `OtpBindingContainer.kt` before believing it (quickstart.md Scenario 5)
- [X] T016 FR-002 verified by experiment. A throwaway third config, generator and one `@IntoMap`
      registration compiled with `./gradlew :core:otp:compileKotlinJvm` succeeding, and
      `CommonOtpGenerator.kt` was not touched — its mtime stayed 23:38:46 while the experiment's
      files were 23:40:38. Scratch work discarded. Note: `git diff --name-only` as written in
      quickstart Scenario 7 is the wrong check here, because it also lists this feature's own
      changes; compare against the pre-experiment state instead.
- [X] T017 Both suites run on 2026-09-02, one platform at a time. Android:
      `./scripts/android-e2e-test.sh` on `Medium_Phone_API_36.1`, `tests="1" failures="0"
      errors="0"` at 19:42:32. Emulator then killed and `adb devices` confirmed empty with no
      `qemu-system` processes. iOS: `./scripts/ios-e2e.sh` on iPhone 17 Pro,
      `Executed 1 test, with 0 failures (0 unexpected)` and `** TEST SUCCEEDED **`. FR-006 and
      SC-004 are verified by their own named commands.
- [X] T018 SC-005 verified: `git diff --name-only -- specs/002-testable-root-child-factory` is
      empty, so feature 003 edited none of it. The command in quickstart Scenario 8 compares
      against `main`, which lists every file of 002 simply because 002 is not committed yet — that
      form of the check is misleading until 002 lands.
- [X] T019 Reviewed against every principle's named check. All pass except Principle X: the change
      adds three `[Metro/SuspiciousUnusedMultibinding]` warnings in `HotpGeneratorTest` and
      `TotpGeneratorTest`, whose `AppScope` test graphs now see a multibinding they do not consume.
      `@Suppress("SuspiciousUnusedMultibinding")` had no effect and was reverted rather than left
      as a dead annotation. The same warning already exists unsuppressed in
      `feature/otp/.../DefaultOtpComponentTest.kt` for the `ActionHandler` multibinding, so it is
      inherent to the `@IntoMap` idiom this repo already uses — but these three instances are new,
      and Principle X's check is "no warning the change introduced". Recorded as unresolved.
- [X] T020 `git add` run across all phases
- [X] T021 Reported. FR-001 to FR-008 all verified by their named commands; every suite named in
      the spec was run. The one gap is Principle X, recorded in T019, not a requirement gap.

---

## Dependencies & Execution Order

- **Phase 1** has no dependencies.
- **Phase 2** needs Phase 1 and blocks both stories.
- **Phase 3 (US1)** needs Phase 2. Tests are written and seen to fail before T007 touches
  production code.
- **Phase 4 (US2)** needs T007, because an empty registry only means something once the dispatcher
  looks one up.
- **Phase 5** needs both stories.

### User Story Dependencies

- **US1 (P1)**: independent once Phase 2 is done. It is the MVP — the Principle VI violation is
  gone at its checkpoint.
- **US2 (P2)**: depends on US1's registry existing. It is the safety property, not a second
  feature.

No task is marked `[P]`. Every task either shares a file with its neighbour or depends on it, and
marking them parallel would contradict the format's own definition.

---

## Implementation Strategy

### MVP

Phases 1 to 3 remove the violation. At the Phase 3 checkpoint, task T024 of
`specs/002-testable-root-child-factory` is answered. Phase 4 adds the failure guarantee and Phase 5
is the evidence Principle IX requires.

---

## Notes

- Tests must be seen to fail before implementation; T006 exists to make that evidence explicit.
- `specs/002-testable-root-child-factory` is never edited. Under Flow-Forward a completed feature
  directory is a historical record, so T024 stays as written there and is answered here.
- This feature does **not** make a third algorithm cost one file. `OtpType`, `OtpEntryMapper` and
  the add-manually screen still enumerate algorithm kinds; that boundary is stated in the spec's
  Assumptions and in [contracts/algorithm-registration.md](./contracts/algorithm-registration.md).

---

## Phase 6: Convergence

Opened 2026-09-03, after `/speckit-clarify`, `/speckit-checklist`, `/speckit-implement` and
`/speckit-converge` were run against this feature. They had been skipped on the first pass; the
findings below are what that skip hid.

- [X] T031 **Closed by amendment, not by a fix.** Constitution 6.0.0 relaxed Principle X: a build
      warning no longer blocks a change, and one inherent to a tool or to an idiom the project
      already uses may stand provided it is named in the change description. `./gradlew allTests`
      names all four warning families: three sites of this feature's `OtpGenerator` multibinding,
      one pre-existing `ActionHandler` multibinding in `feature/otp`, three `RootScope` aggregation
      scopes in `shared`, and one inlineable-constant provider in `core/db`. The original text
      follows.
      ~~**CRITICAL** Resolve the three `[Metro/SuspiciousUnusedMultibinding]` warnings this
      change introduced in `HotpGeneratorTest` and `TotpGeneratorTest`, per Constitution X
      (contradicts). Their `AppScope` test graphs now see a multibinding they do not consume.
      `@Suppress("SuspiciousUnusedMultibinding")` has no effect on this diagnostic and was
      reverted. Either find Metro's real suppression mechanism, have those graphs consume the
      multibinding, or carry an amendment — the identical warning already sits unsuppressed in
      `feature/otp/.../DefaultOtpComponentTest.kt`, so the idiom itself is the cause.~~
- [X] T032 Both run on 2026-09-03, the first time either has been run for this branch.
      `./gradlew allTests` passed in 33s across every runnable target, 0 failed tasks.
      `./gradlew koverVerify` passed in 21s, clearing the 80% line coverage bar — which matters
      because both features added production code and neither had been measured against it.
- [X] T033 Both suites re-run on 2026-09-03 against the current dispatcher, one platform at a time.
      Android: `tests="1" failures="0" errors="0"` at 21:23:41 on `Medium_Phone_API_36.1`. The
      emulator was then killed and `adb devices` confirmed empty with no `qemu-system` processes
      before iOS started. iOS: `Executed 1 test, with 0 failures (0 unexpected)` and
      `** TEST SUCCEEDED **` on iPhone 17 Pro. The earlier runs certified a dispatcher that had
      since been rewritten twice — for the clarification, then for FR-003's withdrawal — so this
      replaces stale evidence rather than repeating a passing check.
- [X] T034 Recorded. `/speckit-clarify` added FR-003 and FR-009 after `tasks.md` was written.
      FR-003 has since been withdrawn — no command could verify it once `AGENTS.md` forbade
      asserting exception messages, and Principle IX does not allow a requirement that names none.
      FR-009 stands and is verified by `SecretTest` through `./gradlew :core:otp:jvmTest`.

> Numbering resumes at T031 rather than T022. `T024` appears in the Notes above as a cross-reference
> to a task in `specs/002-testable-root-child-factory`, and reusing that number here would let any
> tool that matches task IDs by pattern conflate the two.

---

## Phase 7: Test rules applied

`AGENTS.md` gained assert rules mid-feature: one assert per test, the actual extracted to a
variable, no compound calls or computed expectations in the assertion, and no asserting an
exception message.

- [X] T035 Rewrote `CommonOtpGeneratorTest` to full literals with no helper functions, per the
      standing "No helper functions in tests" rule an earlier refactor had broken. Three tests
      remain: two routing, one `assertFailsWith` and nothing more.
- [X] T036 Brought `SecretTest`'s four redaction cases into line — one assert each, actual
      extracted, expected a literal. Proved they can fail by making `Secret.toString()` print its
      bytes: all four went red, and green again on restore.
- [X] T037 Fixed. Four `SecretTest` cases took their expected value from a function call in the
      assertion body. `assertContentEquals(byteArrayOf(1, 2, 3), secret.bytes())` now takes an
      `expected` val and an extracted `actual`; `assertEquals(one.hashCode(), another.hashCode())`
      had the same fault on both sides and now compares into a `sameHashCode` val. No computed
      expectation remains in the file, and `allTests` covers it on every platform.
