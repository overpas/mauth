---

description: "Task list for Constitution Actualization"
---

# Tasks: Constitution Actualization

**Input**: Design documents from `/specs/001-constitution-actualization/`

**Prerequisites**: [plan.md](./plan.md), [spec.md](./spec.md), [research.md](./research.md),
[data-model.md](./data-model.md), [contracts/](./contracts/)

**Tests**: Test tasks are included and are **not** optional here. Principle VIII requires every
behaviour change to arrive with a test that fails without it, and the project works test-first.

**Organization**: Tasks are grouped by user story. Each story is one shippable slice with its own
verifying command.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel — different files, no dependency on an incomplete task
- **[Story]**: Which user story the task belongs to (US1–US6)
- Every task names its exact file path

## Path Conventions

Kotlin Multiplatform, 20 Gradle modules. Production code sits in `<module>/src/commonMain/kotlin/`,
ordinary tests in `<module>/src/commonTest/kotlin/`, Compose UI tests in `<module>/src/uiTest/`,
and JVM-only tests in `<module>/src/jvmTest/kotlin/`. See the structure section of
[plan.md](./plan.md).

---

## Phase 1: Setup

**Purpose**: Establish the green baseline that behaviour preservation is measured against.

- [X] T001 Run `./gradlew allTests`, `./gradlew koverVerify`, `./scripts/android-e2e-test.sh` and `./scripts/ios-e2e.sh`, and record which passed in the working notes for this feature. A suite that already fails is not evidence of anything later — say so plainly rather than omitting it.

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: none.

This phase is deliberately empty. The six stories share no new infrastructure: nothing is added that
they all sit on, no schema changes, and no dependency is introduced. Inventing a foundational task
here would be the speculative seam Principle IV forbids.

Two ordering constraints exist between stories, and they are recorded in Dependencies below rather
than hoisted into this phase, because each affects exactly two stories.

**Checkpoint**: after T001, User Story 1 can begin.

---

## Phase 3: User Story 1 - A stored secret is no easier to reach than it must be (Priority: P1) 🎯 MVP

**Goal**: Stop the plaintext secret store leaving the device by backup, stop one unreadable stored
row denying the user every other entry, and stop a secret being printable by accident.

**Independent Test**: Install the app, add an entry, run a platform backup, and confirm the package
does not participate. Separately, write an unrecognised type into the stored data and confirm every
other entry still appears.

**Note on scope**: the `Secret` type is introduced here rather than in User Story 5, because
FR-003 — a secret must not appear in any text the app produces — depends on it. `HotpConfig` and
`TotpConfig` are data classes whose generated `toString` prints every property, so the redacting
`toString` is a US1 deliverable. US5 keeps the two ownership moves that do not involve it.

### Tests for User Story 1

> Write these first and confirm they fail before implementing.

- [X] T002 [P] [US1] Test that two secrets built from equal byte contents are equal and share a hash code, and that two built from different contents are not, in `core/otp/src/commonTest/kotlin/by/overpas/mauth/core/otp/SecretTest.kt`
- [X] T003 [P] [US1] Test that a secret's text form contains none of its bytes, in `core/otp/src/commonTest/kotlin/by/overpas/mauth/core/otp/SecretTest.kt`
- [X] T004 [P] [US1] Test that mutating the array passed in, and the array handed back, leaves the secret unchanged, in `core/otp/src/commonTest/kotlin/by/overpas/mauth/core/otp/SecretTest.kt`
- [X] T005 [P] [US1] Test that mapping a stored row whose `otpType` is not a known value yields no entry, in `core/db/src/commonTest/kotlin/by/overpas/mauth/core/db/OtpEntryMapperTest.kt`
- [X] T006 [P] [US1] Test that mapping a stored row whose `hashingAlgorithm` is not a known value yields no entry, in `core/db/src/commonTest/kotlin/by/overpas/mauth/core/db/OtpEntryMapperTest.kt`
- [X] T007 [P] [US1] Test that a table holding one unreadable row and two readable ones serves exactly the two, through both `all()` and `getAll()`, in `core/db/src/jvmTest/kotlin/by/overpas/mauth/core/db/SqliteOtpDbTest.kt`

### Implementation for User Story 1

- [X] T008 [US1] Add `Secret` in `core/otp/src/commonMain/kotlin/by/overpas/mauth/core/otp/Secret.kt` — content-based `equals`/`hashCode`, a `toString` that prints no bytes, and a defensive copy on construction and on byte access, per [data-model.md](./data-model.md)
- [X] T009 [US1] Replace `key: ByteArray` with `secret: Secret` in `core/otp/src/commonMain/kotlin/by/overpas/mauth/core/otp/OtpConfig.kt`
- [X] T010 [US1] Delete the hand-written `equals` and `hashCode` from `core/otp/src/commonMain/kotlin/by/overpas/mauth/core/otp/HotpConfig.kt` and `TotpConfig.kt` and let `data class` generate them (depends on T008, T009)
- [X] T011 [US1] Read the secret's bytes for the HMAC in `core/otp/src/commonMain/kotlin/by/overpas/mauth/core/otp/HotpGenerator.kt` and `TotpGenerator.kt`
- [X] T012 [US1] Update the config construction in `core/otp/src/commonTest/kotlin/by/overpas/mauth/core/otp/HotpGeneratorTest.kt` and `TotpGeneratorTest.kt` — the RFC vectors must still pass unchanged, which is the proof that generation did not move
- [X] T013 [US1] Map to and from `Secret` in `core/db/src/commonMain/kotlin/by/overpas/mauth/core/db/OtpEntryMapper.kt`, and update `core/db/src/commonTest/.../OtpEntryMapperTest.kt` and `core/db/src/jvmTest/.../SqliteOtpDbTest.kt`
- [X] T014 [US1] Update the remaining config construction sites: `feature/add/manual/src/commonMain/.../handlers/OnSaveClickIntentHandler.kt`, `feature/add/manual/src/commonTest/.../handlers/OnSaveClickIntentHandlerTest.kt`, `feature/otp/src/commonTest/.../ComputeOtpHandlerTest.kt`, `feature/otp/src/commonTest/.../OtpStoreTest.kt`, `feature/otp/src/uiTest/.../OtpUiTest.kt`
- [X] T015 [US1] Change `map(otpEntry)` to return `OtpInfo?`, returning null on an unrecognised `otpType` or `hashingAlgorithm`, in `core/db/src/commonMain/kotlin/by/overpas/mauth/core/db/OtpEntryMapper.kt` (depends on T005, T006)
- [X] T016 [US1] Change `map(mapper::map)` to `mapNotNull(mapper::map)` in `all()` and `getAll()` in `core/db/src/commonMain/kotlin/by/overpas/mauth/core/db/OtpDb.kt` (depends on T015)
- [X] T017 [P] [US1] Set `android:allowBackup="false"` on `<application>` in `androidApp/src/main/AndroidManifest.xml`
- [X] T018 [US1] Verify: `./gradlew :core:otp:allTests`, `./gradlew :core:db:allTests`, `./gradlew allTests`, and on a connected device `./gradlew :androidApp:installDebug && adb shell bmgr backupnow by.overpas.mauth` reports the package does not participate

**Checkpoint**: FR-001, FR-002 and FR-003 are met. Secrets no longer leave by backup, one bad row no
longer denies the store, and no secret can be printed.

---

## Phase 4: User Story 2 - Every module states what it holds (Priority: P2)

**Goal**: A developer can name what any of the 20 modules holds and who calls it without opening it.

**Independent Test**: Read only the READMEs, state what each module holds, then open each module and
confirm the statement was right.

**Fully parallel with every other story** — it creates only new `.md` files and touches no Kotlin.

- [X] T019 [P] [US2] Write `core/arch/README.md` and `core/platform/README.md`, each drawing an explicit boundary around what does and does not belong in it. These two are the ones the audit could not judge: `core:arch` holds MVI primitives, Decompose scope glue and dispatcher provision; `core:platform` holds target detection, per-target service access and desktop state saving
- [X] T020 [P] [US2] Write `core/db/README.md`, `core/design/README.md`, `core/otp/README.md`, `core/strings/README.md`, `core/system/README.md` and `core/ui-test/README.md`
- [X] T021 [P] [US2] Write `shared/README.md`, `androidApp/README.md` and `desktopApp/README.md`
- [X] T022 [P] [US2] Write `feature/otp/README.md`, `feature/main-menu/README.md` and `feature/add/manual/README.md`
- [X] T023 [P] [US2] Write `feature/otp/tags/README.md`, `feature/main-menu/tags/README.md`, `feature/add/manual/tags/README.md`, `feature/otp/ui-test/README.md`, `feature/main-menu/ui-test/README.md` and `feature/add/manual/ui-test/README.md`
- [X] T024 [P] [US2] Replace the Kotlin Multiplatform starter text in `README.md` at the repository root with what this application actually is, keeping the build and test commands that are still correct
- [X] T025 [US2] Verify: the README loop in [quickstart.md](./quickstart.md) Step 2 prints nothing, and every README is one to five sentences that names its callers and lists no files
- [X] T026 [US2] `git add` all 21 new README files

**Checkpoint**: FR-004 and FR-005 are met; SC-001 is answerable for 20 of 20 modules.

---

## Phase 5: User Story 3 - Nothing is reachable that need not be (Priority: P3)

**Goal**: Every declaration carries the narrowest visibility that compiles, and no construct hands
out state a caller can write directly.

**Independent Test**: Narrow each declaration and build. The compiler settles every case — anything
another module genuinely needs fails the build and stays public.

- [X] T027 [P] [US3] Mark `OtpStore` internal in `feature/otp/src/commonMain/kotlin/by/overpas/mauth/feature/otp/OtpStore.kt`
- [X] T028 [P] [US3] Mark `MainMenuStore` internal in `feature/main-menu/src/commonMain/kotlin/by/overpas/mauth/feature/main/menu/MainMenuStore.kt`
- [X] T029 [P] [US3] Mark `AddManualStore` internal in `feature/add/manual/src/commonMain/kotlin/by/overpas/mauth/feature/add/manual/AddManualStore.kt`, and `AddManualStoreFactory` internal in `AddManualStoreFactory.kt`, matching the already-internal `MainMenuStoreFactory`
- [X] T030 [P] [US3] Mark `OtpGenerator` internal in `core/otp/src/commonMain/kotlin/by/overpas/mauth/core/otp/OtpGenerator.kt` — `CommonOtpGenerator` stays public as the module's facade
- [X] T031 [P] [US3] Mark the nested `Factory` internal in `feature/main-menu/src/commonMain/.../MainMenuComponent.kt` and `feature/add/manual/src/commonMain/.../AddManualComponent.kt`, matching `feature/otp/src/commonMain/.../OtpComponent.kt:37`
- [X] T032 [US3] Hold the mutable state privately and expose read-only views of `stateFlow`, `dispatchedMessages`, `forwardedActions` and `publishedLabels` in `core/arch/src/commonMain/kotlin/by/overpas/mauth/core/arch/mvi/TestSafeCoroutineExecutorScope.kt`
- [X] T033 [US3] Update every test in `feature/otp`, `feature/main-menu` and `feature/add/manual` that writes to those four members so it goes through `dispatch`, `forward` or `publish` instead (depends on T032)
- [X] T034 [P] [US3] Annotate `PreviewOtpComponent.state` as `StateFlow<OtpState>` in `feature/otp/src/commonMain/kotlin/by/overpas/mauth/feature/otp/OtpComponent.kt:54`, matching `AddManualComponent.kt:137`
- [X] T035 [P] [US3] Expose `otpInfos` as a read-only list in `feature/add/manual/src/uiTest/kotlin/by/overpas/mauth/feature/add/manual/FakeAddManualDependencies.kt`
- [X] T036 [US3] Verify: `./gradlew build` and `./gradlew allTests`. Do **not** narrow the `@ContributesTo(AppScope::class)` provider objects in `core:*` — their aggregating graph lives in `:shared`, so they are correctly public
- [X] T037 [US3] Correct `specs/001-constitution-actualization/contracts/module-surfaces.md` for any declaration the compiler proved must stay public

**Checkpoint**: FR-006 and FR-007 are met.

---

## Phase 6: User Story 4 - The name carries the meaning (Priority: P4)

**Goal**: No comment, no untracked placeholder, no abstraction without a second implementation, and
no name outside its range or spelled two ways.

**Independent Test**: The comment and placeholder search prints nothing, and each renamed
declaration is clear from its name and signature alone.

- [X] T038 [US4] Confirm Metro constructor-injects an `@Inject` class with no explicit binding, by removing one validator interface and generating the graph. If it does not, add an explicit provider — do not restore the interface. This settles research decision 4 before T041 depends on it
- [X] T039 [P] [US4] Delete the fourteen-line comment block from `feature/add/manual/src/commonMain/kotlin/by/overpas/mauth/feature/add/manual/CounterInputSanitizer.kt` and add nothing in its place — the nineteen cases in `CounterInputSanitizerTest.kt` already state everything it said
- [X] T040 [P] [US4] Replace the eleven `TODO("Not yet implemented")` bodies in `PreviewAddManualComponent` at `feature/add/manual/src/commonMain/.../AddManualComponent.kt:140-180` and the one in `PreviewMainMenuComponent` at `feature/main-menu/src/commonMain/.../MainMenuComponent.kt:62` with empty bodies
- [X] T041 [US4] Collapse `NameValidator`, `SecretValidator` and `CounterValidator` from an interface with a nested `Impl` into a single class each, keeping `@Inject` and dropping `@ContributesBinding`, in `feature/add/manual/src/commonMain/kotlin/by/overpas/mauth/feature/add/manual/` (depends on T038)
- [X] T042 [US4] Update the three handlers and six tests that name a validator: `handlers/OnNameChangeIntentHandler.kt`, `OnSecretChangeIntentHandler.kt`, `OnCounterChangeIntentHandler.kt`, and `NameValidatorTest.kt`, `SecretValidatorTest.kt`, `CounterValidatorTest.kt`, `OnNameChangeIntentHandlerTest.kt`, `OnSecretChangeIntentHandlerTest.kt`, `OnCounterChangeIntentHandlerTest.kt` — `Validator.Impl()` becomes `Validator()` (depends on T041)
- [X] T043 [US4] Rename all eleven handlers in `feature/add/manual/src/commonMain/kotlin/by/overpas/mauth/feature/add/manual/handlers/` from `On<Event>IntentHandler` to `On<Event>Handler`, with their test files, and update the `@IntoMap` bindings in `di/AddManualBindings.kt`. This brings the two six-word names inside the range and matches `ComputeOtpHandler` in `feature:otp`
- [X] T044 [US4] Spell `Props` as `Properties` in `AddManualStore.Intent.OnAdditionalPropsClick`, `AddManualStore.Message.ToggleAdditionalProps`, `AddManualComponent.kt`, `di/AddManualBindings.kt`, the renamed handler and its test — the state field is already `showAdditionalProperties` (depends on T043)
- [X] T045 [P] [US4] Rename `OTP_TEXT` to `TEXT` in `feature/otp/tags/src/commonMain/kotlin/by/overpas/mauth/feature/otp/ui/OtpTags.kt` and update all four call sites: `feature/otp/src/commonMain/.../ui/OtpUi.kt:40`, `feature/otp/ui-test/src/commonMain/.../ui/OtpPage.kt:15,32`, and `iosApp/iosAppUITests/Pages/OtpPage.swift:6`, which reads it through the exported framework
- [X] T046 [P] [US4] Rename `mainMenuComponent` to `component` in `RootComponent.Child.MainMenu` in `shared/src/commonMain/kotlin/by/overpas/mauth/DefaultRootComponent.kt` and its construction in `DefaultRootChildFactory.kt`, matching the `AddManual` sibling
- [X] T047 [P] [US4] Settle one spelling across `core/platform/src/androidMain/.../di/AndroidPlatformApiGraph.kt`, `core/platform/src/jvmMain/.../di/JvmPlatformApiGraph.kt` and `core/platform/src/iosMain/.../di/IosPlatformGraph.kt`, which currently name one concept two ways
- [X] T048 [P] [US4] Rename the `hOtpGenerator` and `tOtpGenerator` parameters in `core/otp/src/commonMain/kotlin/by/overpas/mauth/core/otp/CommonOtpGenerator.kt` and `di/OtpBindingContainer.kt` — the casing is an invented abbreviation
- [X] T049 [US4] Verify: the comment and placeholder search in [quickstart.md](./quickstart.md) Step 4 prints nothing where it currently prints thirteen lines, then `./gradlew build` and `./gradlew allTests`

**Checkpoint**: FR-008 through FR-011 are met.

---

## Phase 7: User Story 5 - A type holds its own invariants (Priority: P5)

**Goal**: Each rule has one home and no caller restates it.

**Independent Test**: Change each rule where it lives and confirm every caller follows with no
further edit.

**Note**: this story's secret-equality item shipped in Phase 3 with `Secret`, so what remains is the
counter range and the restated cast.

### Tests for User Story 5

- [X] T050 [P] [US5] Test that an out-of-range counter yields an error carrying the bounds it was judged against, in `feature/add/manual/src/commonTest/kotlin/by/overpas/mauth/feature/add/manual/CounterValidatorTest.kt`

### Implementation for User Story 5

- [X] T051 [US5] Turn `CounterError.OutOfRange` into a data class carrying `min` and `max` in `feature/add/manual/src/commonMain/kotlin/by/overpas/mauth/feature/add/manual/CounterError.kt`, and make `CounterValidator` hold the bounds privately and put them into the error it returns
- [X] T052 [US5] Read `error.min` and `error.max` in `CounterError.text` and delete the `CounterValidator` import from `feature/add/manual/src/commonMain/kotlin/by/overpas/mauth/feature/add/manual/ui/AddManualComponents.kt:28,76-80` (depends on T051)
- [X] T053 [US5] Replace `RootChildFactory<Any>` with `RootChildFactory<DefaultRootComponent.Config>` in `shared/src/commonMain/kotlin/by/overpas/mauth/RootStackNavigator.kt:19`, `di/AppGraphProviders.kt:19`, `di/RootDependencies.kt:7` and `di/RootGraphProviders.kt:20`, then delete the unchecked cast at `di/AppGraphProviders.kt:20` and at `shared/src/uiTest/kotlin/by/overpas/mauth/FakeDefaultRootChildFactory.kt:32`
- [X] T054 [US5] Verify: `./gradlew :feature:add:manual:allTests`, `./gradlew :shared:jvmTest`, `./gradlew allTests`. Change the counter bounds in `CounterValidator` and confirm the message follows with no edit outside that file

**Checkpoint**: FR-012 is met.

---

## Phase 8: User Story 6 - Logic that runs has a test that fails without it (Priority: P6)

**Goal**: The untested constructs get tests, written against the shape the earlier stories left.

**Independent Test**: Revert each construct under test and confirm the new test goes red.

- [X] T055 [P] [US6] Add `implementation(projects.core.uiTest)` and `implementation(libs.ultron.compose)` to the `commonTest` dependencies in `core/design/build.gradle.kts`. No source-set wiring is needed — `kmp-compose-lib` already provides it
- [X] T056 [P] [US6] Add a Compose UI test for `EnumDropdownField` in `core/design/src/uiTest/kotlin/by/overpas/mauth/core/design/EnumDropdownFieldTest.kt`, extending `ComposeUiTestBase` and driving it with Ultron through the tag the component takes as a parameter (depends on T055)
- [X] T057 [P] [US6] Add a Compose UI test for `ValidatedTextField` in `core/design/src/uiTest/kotlin/by/overpas/mauth/core/design/ValidatedTextFieldTest.kt` (depends on T055)
- [X] T058 [P] [US6] Add a test for `RootStackNavigator` covering the initial stack and back handling, in `shared/src/commonTest/kotlin/by/overpas/mauth/RootStackNavigatorTest.kt`
- [X] T059 [P] [US6] Add a test for `RootAddManualNavigator` in `shared/src/commonTest/kotlin/by/overpas/mauth/nav/RootAddManualNavigatorTest.kt`, mirroring the existing `RootMainMenuNavigatorTest.kt`
- [ ] T060 [P] [US6] **NOT DONE** — Add a test for `DefaultRootChildFactory` covering both config branches, in `shared/src/commonTest/kotlin/by/overpas/mauth/DefaultRootChildFactoryTest.kt`. **Blocked**: the factory takes `AppGraphProviders`, so constructing it means building the whole application graph, which needs a `PlatformApi`. `PlatformApi` is an `expect interface` whose members differ per target, so no fake for it can exist in `commonTest`, and a real `AppGraph` would also pull in a live SQLite driver — an integration test, not a unit test. Its two branches are covered indirectly today by the Android and iOS end-to-end tests, which drive the real app through both children. The fix is to narrow what the factory depends on rather than to widen the test; that is a design change no task here authorises, so it is left for a follow-up spec.
- [X] T061 [P] [US6] **Superseded** — tests for `MainMenuStoreFactory` and `MainMenuExecutorFactory` were written, then deleted. Each factory holds no logic: it is a call to `dispatchingHandlerExecutor` with its own constructor arguments. The tests therefore asserted the behaviour of `DispatchingHandlerExecutor` through a trivial wrapper, and of a handler the test itself supplied. Replaced by `core/arch/src/commonTest/kotlin/by/overpas/mauth/core/arch/mvi/DispatchingHandlerExecutorTest.kt`, which owns that risk once instead of three times. The factories stay covered by the component and store tests that build real graphs, and `koverVerify` still passes.
- [X] T062 [P] [US6] **Superseded** — same as T061 for `feature:add:manual`, and the pre-existing `OtpExecutorFactoryTest` was deleted with them: its only assertion was `assertTrue("...", true)`, a tautology that could not fail. All three are replaced by `DispatchingHandlerExecutorTest`.
- [X] T063 [US6] Verify: `./gradlew allTests` and `./gradlew koverVerify`. For each new test, revert the construct it covers and confirm the test fails before accepting it

**Checkpoint**: FR-013 is met.

---

## Phase 9: Polish & Cross-Cutting Concerns

- [X] T064 Reconcile `specs/001-constitution-actualization/contracts/module-surfaces.md` and `data-model.md` with what actually shipped, so the contract describes the code rather than the intention
- [X] T065 Run `./gradlew build` and confirm it prints no warning that T001 did not — Principle X
- [X] T066 Run the whole of [quickstart.md](./quickstart.md), including `./scripts/android-e2e-test.sh` and `./scripts/ios-e2e.sh`, as the evidence for FR-015
- [X] T067 `git add` every file created across all phases
- [X] T068 Report completion against each of FR-001 to FR-015 with the command output that settles it, naming any suite that did not run and what that leaves unverified — Principle IX treats a claim without output as a guess

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: no dependencies
- **Foundational (Phase 2)**: empty — blocks nothing
- **User stories (Phases 3–8)**: each depends only on Phase 1
- **Polish (Phase 9)**: depends on every story being complete

### User Story Dependencies

- **US2 (P2)** is independent of everything. It creates only `.md` files, so it can run at any time,
  including alongside any other story.
- **US1 (P1)** must complete before **US5 (P5)**. Both touch `OtpEntryMapper.kt`, and US1 introduces
  the `Secret` type that US5's story text refers to.
- **US3 (P3)** must complete before **US4 (P4)**. Both touch `AddManualStore.kt` and
  `AddManualComponent.kt` — US3 changes their visibility, US4 renames inside them.
- **US6 (P6)** goes last by design, not by dependency: its tests should be written against the shape
  US1 and US5 leave behind, not the shape being replaced.

### Within Each User Story

- Tests are written first and must fail before the implementation lands
- The `Secret` type before the configs that hold it, the configs before their callers
- The mapper's return type before the store that filters on it
- The error type before the message that reads it

### Parallel Opportunities

- **US2 entirely**: T019–T024 are six independent sets of new files, and the whole story runs
  alongside any other
- **US1 tests**: T002–T007 are six independent test cases across three files
- **US3 visibility**: T027–T031, T034 and T035 each touch a different file
- **US4 renames**: T045–T048 are four unrelated renames in four modules
- **US6 tests**: T056–T062 are seven independent test files

---

## Parallel Example: User Story 1

```bash
# Write all six failing tests first, in parallel:
Task: "Secret equality and hash code in core/otp/src/commonTest/.../SecretTest.kt"
Task: "Secret text form prints no bytes in core/otp/src/commonTest/.../SecretTest.kt"
Task: "Secret defensive copies in core/otp/src/commonTest/.../SecretTest.kt"
Task: "Unrecognised otpType yields no entry in core/db/src/commonTest/.../OtpEntryMapperTest.kt"
Task: "Unrecognised hashingAlgorithm yields no entry in core/db/src/commonTest/.../OtpEntryMapperTest.kt"
Task: "One unreadable row does not deny the other two in core/db/src/jvmTest/.../SqliteOtpDbTest.kt"

# Then the manifest change, which shares no file with any of them:
Task: "allowBackup=false in androidApp/src/main/AndroidManifest.xml"
```

---

## Implementation Strategy

### MVP First (User Story 1 only)

1. Complete Phase 1 to get the baseline
2. Complete Phase 3
3. **Stop and validate**: run T018 in full, including the backup check on a device
4. This alone is worth shipping — it is the only slice where a defect harms a user rather than a
   reader

### Incremental Delivery

Each story is a commit that stands on its own and leaves the build green:

1. Baseline → US1 (secrets) → **ship**
2. US2 (READMEs) — independent, ship whenever it is done
3. US3 (visibility) → US4 (names) → **ship**
4. US5 (ownership) → US6 (tests) → **ship**
5. Phase 9 closes the feature with the full verification run

### Notes

- `[P]` means a different file and no dependency on an incomplete task
- The constitution forbids code comments, so no task adds one — a rename or a split is the answer
  where a comment would have been
- Every file created must be staged in the same turn that creates it
- Three findings from the audit are deliberate non-changes and appear in no task here: each feature's
  store-state mirror, the two-parameter dispatch in `DispatchingCommonOtpGenerator`, and page object
  method length. Their reasons are recorded in the Assumptions section of [spec.md](./spec.md)
