# Implementation Plan: Constitution Actualization

**Branch**: `sdd` | **Date**: 2026-09-01 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/001-constitution-actualization/spec.md`

## Summary

Bring the existing codebase into compliance with the eleven principles of
`.specify/memory/constitution.md`, which was adopted after the code was written. Behaviour stays
identical; the change is to visibility, names, ownership of rules, module documentation, and test
coverage, plus the two cheapest parts of the secret-exposure gap.

The technical approach is to work the six user stories in priority order as six independent slices,
each verifiable by one command. Nothing new is designed: every change either narrows a surface,
removes a seam that has no second implementation, moves a rule to the construct that owns it, or
documents what a module already holds. Two findings turned out to be simpler than the audit
suggested — the `RootChildFactory` casts are removable without variance tricks, and `core:design`
already has a test source set through its convention plugin — and three findings are deliberate
non-changes recorded in the spec's Assumptions.

## Technical Context

**Language/Version**: Kotlin 2.4.10, Gradle 9.4.1, JVM toolchain 21

**Primary Dependencies**: Compose Multiplatform 1.11.1, Decompose 3.5.0, MviKotlin 4.4.0,
Metro 1.3.2 (DI), SQLDelight 2.3.2, `dev.whyoleg.cryptography` 0.6.0 (HMAC/SHA),
`io.matthewnelson.encoding` 2.6.0 (Base32), Ultron 2.6.5 (UI tests), Kover 0.9.9

**Storage**: SQLite through SQLDelight, one `OtpEntry` table, unencrypted at rest on all three
platforms — tracked debt, out of scope, see spec Assumptions

**Testing**: `kotlin.test` in `src/commonTest`; Compose UI tests in `src/uiTest` on JVM, iOS,
Robolectric and device; page objects in per-feature `ui-test` modules; XCUITest for iOS end-to-end;
Kover gate at 80% line coverage

**Target Platform**: Android (min SDK 24, compile SDK 37), iOS, Desktop (JVM)

**Project Type**: Kotlin Multiplatform application, shared Compose UI, 20 Gradle modules

**Performance Goals**: N/A — no behaviour changes, so no performance target moves

**Constraints**: behaviour-preserving (both end-to-end suites green before and after); no new build
warning; line coverage stays at or above 80%; module boundaries do not move

**Scale/Scope**: 198 Kotlin files, ~9,170 lines, 20 modules; roughly 40 declarations touched plus
20 new README files

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

This feature's subject is the constitution itself, so each principle is both a gate and a
deliverable. The gate below asks whether the *plan* complies, not whether the current code does.

| Principle | Gate on this plan | Status |
|---|---|---|
| I Naming | Every renamed declaration lands inside its range; the amendment that made the range workable is already in place (5.3.1) | PASS |
| II Encapsulation | Each rule moved gets exactly one home: the counter range moves to the error, secret equality moves to `Secret` | PASS |
| III Isolation | Every narrowing is settled by the compiler, not by judgement; a declaration another module needs fails the build and stays | PASS |
| IV Simplicity | The plan removes three abstractions and adds exactly one type (`Secret`), which has two call sites on arrival | PASS |
| V Reusability | `Secret` is introduced because two configurations must change together for the same reason | PASS |
| VI Scalable growth | No new collaborator kind; the one borderline case is a recorded non-change | PASS |
| VII Modularity | No module is added, split, or merged; 20 READMEs are added | PASS |
| VIII Testability | Every behaviour change in US1 and US5 arrives with a test; US6 is entirely tests | PASS |
| IX Verifiable completeness | Every FR in the spec names its command; `quickstart.md` runs them in order | PASS |
| X Clean change | The plan deletes the one comment and the twelve placeholders rather than annotating them | PASS |
| XI Security | US1 narrows the exposure and adds a test for the stored-input path; the encryption gap is left open but not deepened | PASS |

**Complexity Tracking is empty**: no gate failed, so no violation needs justification.

### Re-check after Phase 1 design

The design changed three things the gate cares about, and all three hold.

- **Principle IV**: the design adds exactly one type, `Secret`, and it arrives with two call sites —
  the generators in `core:otp` and the mapper in `core:db` — so it is not a speculative seam. It
  also removes three abstractions and one type parameter's worth of casting, so the design is a net
  reduction in construction. No dependency was added, so none needs justifying.
- **Principle III**: `Secret` must be public because `core:db` both builds one and reads it back.
  Its bytes are handed out as a copy rather than as the array it holds, so a public type does not
  become published mutable state.
- **Principle II**: the two ownership moves each land in one home — equality in `Secret`, the
  counter range on `CounterError.OutOfRange`. Neither leaves a caller able to restate the rule.

Research reversed two audit findings in the direction of less work, not more: the `RootChildFactory`
casts need no variance change, and `core:design` already has a test source set. Neither reversal
opens a gate.

## Project Structure

### Documentation (this feature)

```text
specs/001-constitution-actualization/
├── plan.md              # This file
├── research.md          # Phase 0: the eight decisions this plan rests on
├── data-model.md        # Phase 1: Secret, OtpConfig, and the stored-entry read path
├── quickstart.md        # Phase 1: how to verify each slice
├── contracts/
│   └── module-surfaces.md   # Phase 1: the public surface of each touched module, before and after
├── checklists/
│   └── requirements.md  # Spec quality checklist (/speckit-specify output)
├── spec.md              # Feature specification
└── tasks.md             # Phase 2 output (/speckit-tasks — NOT created here)
```

### Source Code (repository root)

```text
shared/                    # app shell: App(), root navigation, root DI graph
core/
├── arch/                  # MVI primitives, Decompose scope glue, dispatcher DI
├── db/                    # SQLDelight store and the stored-entry mapper
├── design/                # shared Compose fields
├── otp/                   # HOTP/TOTP generation, Base32, the new Secret type
├── platform/              # target detection, per-target service access, desktop state saving
├── strings/               # string resources
├── system/                # clock
└── ui-test/               # the Compose UI test base
feature/
├── otp/         + tags/ + ui-test/
├── main-menu/   + tags/ + ui-test/
└── add/manual/  + tags/ + ui-test/
androidApp/                # Android entry point, manifest, end-to-end tests
desktopApp/                # Desktop entry point
iosApp/                    # Xcode project, XCUITest end-to-end tests
build-logic/               # convention plugins
```

**Structure Decision**: The existing structure is kept exactly as it is. Principle VII's check is
that the dependency graph is acyclic and no `core:*` names a `feature:*`; the audit confirmed both
already hold, so this feature adds no module and moves no file between modules. The one structural
question the audit raised — whether `core:platform` and `core:arch` are grab-bags — is answered by
the README each must now carry rather than by a split, per the spec's Assumptions.

Every module directory listed above gains a `README.md` at its root. The three nested `tags` and
`ui-test` modules under each feature each get their own, because `settings.gradle.kts` includes
them as separate Gradle modules and Principle VII scopes the requirement to the module, not the
feature.

## Complexity Tracking

No Constitution Check gate failed, so this section is empty.
