# Feature Specification: Constitution Actualization

**Feature Branch**: `sdd`

**Created**: 2026-09-01

**Status**: Draft

**Input**: User description: "I want to actualize the codebase according to
`.specify/memory/constitution.md` principles"

## User Scenarios & Testing *(mandatory)*

The constitution was adopted after the code was written, so no part of the codebase has ever been
held to it. A full audit of all 198 Kotlin files against all eleven principles found the structure
sound — the module graph is acyclic, cryptography comes from vetted libraries, no test uses a mock,
and no logging framework exists that could leak a secret — and the gaps concentrated in six areas.
Each area below is one independently shippable slice.

The people served are the developers and reviewers who read this codebase, and the app's users,
whose secrets and working app must come through the change untouched.

### User Story 1 - A stored secret is no easier to reach than it must be (Priority: P1)

A user keeps one-time-password secrets in the app. Those secrets currently sit in an unencrypted
store on every platform. That gap is tracked debt and stays open in this work, but the change must
not deepen it, and the paths that read stored data must stop trusting what they read.

**Why this priority**: This is the only slice where a defect harms a user rather than a reader. A
secret that leaves the device through a platform backup is exposed to anyone who obtains the backup,
and a store that crashes on an unrecognised row denies the user every other secret they hold.

**Independent Test**: Install the app, add an entry, trigger a platform backup, and confirm the
secret store is excluded. Separately, write an unrecognised value into the stored data and confirm
the app still serves every other entry rather than failing to start.

**Acceptance Scenarios**:

1. **Given** an installed app holding at least one secret, **When** the platform performs its
   automatic backup, **Then** the secret store is not included in it.
2. **Given** a stored entry whose algorithm or type value is not one the app recognises, **When** the
   app reads its entries, **Then** it excludes that entry and continues to serve every other entry,
   rather than throwing.
3. **Given** a secret held in memory, **When** any value containing it is converted to text, **Then**
   the secret itself does not appear in that text.

---

### User Story 2 - Every module states what it holds (Priority: P2)

A developer opening this repository cannot currently tell what any module is for without reading its
code. No module carries a README, and the repository's own README is still the unmodified
Kotlin Multiplatform starter text.

**Why this priority**: Principle VII makes a module README mandatory, it is the cheapest slice to
finish, and two modules whose scope the audit could not judge can only be assessed once their stated
purpose exists to compare against.

**Independent Test**: For each module, read only its README and state what the module holds and who
calls it; then open the module and confirm the statement was right.

**Acceptance Scenarios**:

1. **Given** any module in the build, **When** a developer opens its root, **Then** a README of one
   to five sentences states what the module holds and who calls it.
2. **Given** a module README, **When** a developer reads it, **Then** it neither lists the module's
   files nor restates what the code says.
3. **Given** the repository root README, **When** a newcomer reads it, **Then** it describes this
   application rather than a starter template.
4. **Given** the two modules whose breadth the audit could not judge, **When** their READMEs are
   read, **Then** each draws an explicit boundary around what does and does not belong in it.

---

### User Story 3 - Nothing is reachable that need not be (Priority: P3)

Declarations that only their own module uses are currently visible to every module, and three places
hand out state that any caller can modify directly, bypassing the operations that own it.

**Why this priority**: Principle III's rationale is that what is not visible cannot be depended on.
Every day this stays open, another module may take a dependency that then has to be unwound. It
comes after the READMEs because a module's stated purpose tells you what its surface should be.

**Independent Test**: Narrow each declaration named below and confirm the whole build still compiles
— if it does, nothing outside the module needed it.

**Acceptance Scenarios**:

1. **Given** a declaration used only inside its own module, **When** its visibility is narrowed,
   **Then** the build still compiles and all tests still pass.
2. **Given** a construct that owns state and publishes operations to change it, **When** a caller
   holds a reference to it, **Then** the caller can read that state but cannot modify it except
   through those operations.
3. **Given** the provider objects that contribute to the application-wide graph from another module,
   **When** visibility is reviewed, **Then** they remain reachable, because the graph that
   aggregates them lives in a different module.

---

### User Story 4 - The name carries the meaning (Priority: P4)

One declaration is explained by a fourteen-line prose block, twelve unimplemented placeholders sit in
preview code with no tracked issue behind them, three abstractions exist with a single implementation
and no second caller, and several names are either too long for their range or are a second word for
a concept that already has one.

**Why this priority**: These are the breaches a reader trips over most often, and they are
independent of each other, so the slice can be finished in any order internally.

**Independent Test**: Search the production sources for comments and placeholders and confirm neither
appears; read each renamed declaration and confirm its purpose is clear from name and signature
alone.

**Acceptance Scenarios**:

1. **Given** the production sources, **When** they are searched for comments, **Then** none is found,
   and the knowledge the removed prose carried is expressed by named declarations instead.
2. **Given** the production sources, **When** they are searched for unimplemented placeholders,
   **Then** none is found that no tracked issue covers.
3. **Given** an abstraction with exactly one implementation, no test fake, and no need to hide that
   implementation from another module, **When** the abstraction is removed and its implementation
   used directly, **Then** the build still compiles and all tests still pass.
4. **Given** a concept named two different ways in two places, **When** the codebase is read, **Then**
   one word is used for it throughout.
5. **Given** any declaration, **When** its name is counted in words, **Then** it is within the range
   Principle I sets for its kind.

---

### User Story 5 - A type holds its own invariants (Priority: P5)

A raw byte array stands in for a secret, so every type that holds one re-implements the same equality
logic. A range owned by one construct is re-stated where an error message is built. One conversion
that the type system cannot express is written out at two separate places.

**Why this priority**: Principle II's rationale is that a rule with one home changes in one edit.
This slice is smaller in file count than the ones above but changes shared types, so it goes after
the visibility work is settled.

**Independent Test**: Change each rule in its one home and confirm every caller follows without
further edits.

**Acceptance Scenarios**:

1. **Given** two configurations that each hold a secret, **When** either is compared to another of
   its kind, **Then** the comparison behaviour comes from the secret's own type and is written once.
2. **Given** the construct that owns the permitted range of a value, **When** an error message about
   that range is produced, **Then** the message takes the range from that owner rather than
   restating it.
3. **Given** a conversion that two call sites currently perform identically, **When** the code is
   read, **Then** it appears once, in the type that owns it.

---

### User Story 6 - Logic that runs has a test that fails without it (Priority: P6)

One module has no test source set at all, and the root navigation wiring plus several factory and
navigator constructs have no test.

**Why this priority**: Principle VIII is the check that reports hidden coupling, and this slice is
last because the tests should be written against the shape the earlier slices leave behind, not the
shape being replaced.

**Independent Test**: Revert each production construct to its previous behaviour and confirm the new
test fails.

**Acceptance Scenarios**:

1. **Given** a construct that had no test, **When** its behaviour is changed, **Then** at least one
   test fails.
2. **Given** the module that had no test source set, **When** the test suite runs, **Then** its tests
   run alongside every other module's.
3. **Given** the whole test suite, **When** coverage is measured, **Then** it meets the threshold the
   build already enforces.

### Edge Cases

- What happens when the stored data contains a value the app does not recognise? The user must keep
  access to every other entry; one bad row must not deny the whole store.
- What happens to a user who already has entries when the backup setting changes? Their entries stay
  on the device and keep working; only the off-device copy stops being made.
- What happens when narrowing a declaration turns out to break another module? That declaration was
  genuinely part of the module's surface, and it stays reachable — the check is the compile, not the
  guess.
- What happens when removing an abstraction leaves a test unable to substitute a fake? The
  abstraction had a second implementation after all, and it stays.
- What happens if a name cannot be shortened into its range? Principle I says it names more than one
  concept, so the declaration is split rather than abbreviated.

## Requirements *(mandatory)*

### Functional Requirements

Principle IX requires every requirement to name the check that settles it. The command follows each
requirement.

- **FR-001**: The secret store MUST be excluded from automatic platform backup.
  *Verified by*: inspection of the Android application declaration plus `./gradlew allTests`.
- **FR-002**: Reading stored entries MUST treat every stored value as untrusted, excluding an
  unrecognised entry rather than throwing, and MUST carry a test for that path.
  *Verified by*: `./gradlew :core:db:allTests`.
- **FR-003**: A secret MUST NOT appear in the text form of any value that holds it.
  *Verified by*: `./gradlew :core:otp:allTests`.
- **FR-004**: Every module in the build MUST carry a README of one to five sentences stating what it
  holds and who calls it, listing no files.
  *Verified by*: the module README check in `Success Criteria` below, run over
  `settings.gradle.kts`.
- **FR-005**: The repository root README MUST describe this application rather than the starter
  template it currently reproduces.
  *Verified by*: review against the checklist in this feature's `checklists/` directory.
- **FR-006**: Every declaration MUST carry the narrowest visibility that compiles.
  *Verified by*: `./gradlew build` after narrowing — a declaration another module needs fails the
  compile and stays as it was.
- **FR-007**: No construct MUST publish mutable state; a caller reads through a read-only view and
  writes only through the owner's operations.
  *Verified by*: `./gradlew build` plus `./gradlew allTests`.
- **FR-008**: Production sources MUST contain no comment.
  *Verified by*: the comment check in `Success Criteria` below.
- **FR-009**: Production sources MUST contain no unimplemented placeholder that no tracked issue
  covers.
  *Verified by*: the same check as FR-008.
- **FR-010**: Every abstraction MUST have a second implementation, a second caller, or an
  implementation it alone can keep hidden from other modules.
  *Verified by*: `./gradlew build` — removing the abstraction and using the implementation directly
  must still compile.
- **FR-011**: One concept MUST have one word across the codebase, and every name MUST sit within
  Principle I's range for its kind.
  *Verified by*: review against this feature's checklist, then `./gradlew build`.
- **FR-012**: Each rule MUST have exactly one home, and no caller MUST restate it.
  *Verified by*: `./gradlew allTests`.
- **FR-013**: Every construct named in User Story 6 MUST have a test that fails when its behaviour
  changes.
  *Verified by*: `./gradlew allTests` and `./gradlew koverVerify`.
- **FR-014**: The change MUST leave the build free of any new warning.
  *Verified by*: `./gradlew build`.
- **FR-015**: No behaviour visible to a user MUST change.
  *Verified by*: `./scripts/android-e2e-test.sh` and `./scripts/ios-e2e.sh`, both run green before
  and after.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: A developer who has never seen this repository can name what every module holds and
  who calls it by reading only module READMEs — 20 of 20 modules answerable.
- **SC-002**: A user upgrading to this build keeps every entry they had and sees every code they saw
  before; zero user-visible differences across the end-to-end suites on both mobile platforms.
- **SC-003**: A secret held by the app never appears in any text the app produces, and the secret
  store is absent from any automatic off-device copy.
- **SC-004**: A reader can state what any declaration does from its name and signature alone —
  zero comments remain in production sources to consult instead.
- **SC-005**: The whole test suite passes and coverage stays at or above the threshold the build
  already enforces, with no new build warning.

The two mechanical criteria are settled by these checks:

```bash
# SC-001: every module carries a README
for m in shared core/* androidApp desktopApp \
         feature/otp feature/otp/tags feature/otp/ui-test \
         feature/main-menu feature/main-menu/tags feature/main-menu/ui-test \
         feature/add/manual feature/add/manual/tags feature/add/manual/ui-test; do
  [ -f "$m/README.md" ] || echo "missing: $m"
done

# SC-004: no comment and no untracked placeholder in production sources
grep -rn --include='*.kt' -E '(^|[^:])//|/\*|TODO\(' \
  shared/src core/*/src feature/*/src feature/*/*/src androidApp/src desktopApp/src \
  | grep -v '/commonTest/\|/uiTest/\|/jvmTest/\|/androidTest/\|/androidHostTest/'
```

## Assumptions

- **Encrypted storage is out of scope and stays tracked debt.** Secrets are held unencrypted on all
  three platforms today. The constitution permits leaving a protection gap open provided a change
  does not deepen it, and encrypting the store requires key derivation, a platform secure-store
  binding, and a migration for existing entries — that is a feature with its own spec, not part of
  bringing the current code into compliance. This spec closes the cheapest part of the exposure only.
  The follow-up spec must state what Desktop does instead, since Desktop has no secure store
  equivalent to the Android keystore or the iOS keychain.
- **The three shipped features are not retro-specified.** They are the baseline this work brings into
  compliance, and a specification written against code that this same work is about to change would
  be stale before it was read.
- **Module boundaries do not move.** No module is split or merged. Two modules whose breadth the
  audit could not judge are pinned down by the boundary their new READMEs draw, and splitting them
  would be a separate change with its own justification.
- **Three audited findings are deliberate non-changes**, each recorded here with the reason the
  constitution accepts it:
  - Each feature mirrors its store's state into a separate state type the UI reads. The
    architecture requires the UI never to see a store state, and the mapping already has exactly one
    home, so the repetition is correct under Principle V.
  - The construct that picks between the two one-time-password algorithms takes them as two named
    collaborators and branches over them. Principle VI exempts a kind that is not expected to gain
    members, and the two algorithms are fixed by their specifications.
  - Page object method names run past the function range. Principle I exempts test function names,
    and a page object exists only to be called by tests.
- **Principle I was amended before this spec was written.** A feature or module name used as a prefix
  now counts as one word, because it names one concept. Without that amendment roughly a dozen
  interfaces breached the range solely because their feature's name is two words. The constitution
  requires proposing an amendment rather than working around a principle; the version block moved
  from 5.3.0 to 5.3.1, and no open spec was affected because none existed.
- **The end-to-end suites are green before the work starts.** They are the evidence for FR-015, and a
  suite that was already failing cannot show that behaviour was preserved.
