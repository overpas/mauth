# Implementation Plan: Self-Registering OTP Generators

**Branch**: `spec-kit-adoption` | **Date**: 2026-09-02 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/003-self-registering-otp-generators/spec.md`

## Summary

`DispatchingCommonOtpGenerator` branches over `OtpConfig` to pick between two collaborators that
share the `OtpGenerator` type. Principle VI forbids that shape. The branch is replaced by a lookup
in a keyed collection that each algorithm joins with a registration, using the same Metro
`@IntoMap` / `@ClassKey` idiom the project already uses for intent handlers and, since
`specs/002`, for root children.

## Technical Context

**Language/Version**: Kotlin Multiplatform, as pinned by `gradle/libs.versions.toml`

**Primary Dependencies**: Metro 1.3.2 for dependency injection. No new dependency; Principle IV
requires each to be justified against writing the code directly, and nothing here needs one.

**Storage**: N/A — this feature changes how an algorithm is reached, never how a code is computed
or stored.

**Testing**: `kotlin.test` in `core/otp/src/commonTest`, run by `./gradlew :core:otp:jvmTest`.

**Target Platform**: Android, iOS and desktop through `core:otp`.

**Project Type**: Multiplatform library module.

**Performance Goals**: The `core:otp` suite stays under 30 seconds (SC-002).

**Constraints**: No behaviour change (FR-004, FR-006). Both end-to-end suites pass unedited.

**Scale/Scope**: Two algorithms today; the design must absorb the third without editing the
dispatcher.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Gate | Verdict |
|---|---|---|
| I. Naming | Names state intent, within their word ranges | PASS — no new type is introduced, so no new name |
| II. Encapsulation | A construct holds its own invariants | PASS — the dispatcher owns routing, so enforcing "every configuration has a generator" is its own invariant, not a caller re-checking another construct's work |
| III. Isolation | Narrowest visibility that compiles | PASS — the dispatcher stays `internal`; only `CommonOtpGenerator` and `OtpGenerator` remain public, as today |
| IV. Simplicity | An abstraction needs two live implementations or call sites | PASS — no abstraction is added; the registry reuses the existing `OtpGenerator` |
| V. Reusability | Widest scope its meaning allows | PASS — `commonMain` only, and the idiom is the repo's existing one |
| VI. Scalable Dependency Growth | Collaborators sharing a type arrive as a collection; no branch that only picks one | PASS — this is the point of the change |
| VII. Component Modularity | One purpose per module, acyclic | PASS — `core:otp` only, no new module, no new edge |
| VIII. Testability | The change arrives with a test that fails without it | PASS — FR-008 requires it, and the dispatcher has no test today |
| IX. Verifiable Completeness | Every requirement names a command | PASS — FR-001 to FR-008 each name one |
| X. Clean Change | No new warnings, nothing orphaned | PASS — the `when` and the two qualifier-selected parameters go in the same change |
| XI. Security | No secret path touched, no surface widened | **Needs care** — see Complexity Tracking |

Post-design re-check: unchanged. The design removes a branch and adds two registrations. No
principle needs a deviation note.

## Project Structure

### Documentation (this feature)

```text
specs/003-self-registering-otp-generators/
├── plan.md              # This file
├── research.md          # Phase 0 output
├── data-model.md        # Phase 1 output
├── quickstart.md        # Phase 1 output
├── contracts/           # Phase 1 output
├── checklists/
│   └── requirements.md  # Spec quality checklist (/speckit-specify output)
└── tasks.md             # Phase 2 output (/speckit-tasks — NOT created here)
```

### Source Code (repository root)

```text
core/otp/src/
├── commonMain/kotlin/by/overpas/mauth/core/otp/
│   ├── OtpGenerator.kt          # becomes a fun interface
│   ├── CommonOtpGenerator.kt    # loses the when, gains a lookup
│   └── di/OtpBindingContainer.kt # gains two @IntoMap registrations
└── commonTest/kotlin/by/overpas/mauth/core/otp/
    └── CommonOtpGeneratorTest.kt # new — the dispatcher has no test today
```

**Structure Decision**: Everything stays in `core:otp`. The registration lives in
`di/OtpBindingContainer.kt` beside the providers it already holds, so an algorithm's declaration
and its registration sit together.

## Complexity Tracking

No principle needs a deviation note, but one deserves a stated argument rather than a bare PASS.

**Principle XI, Security.** This module computes one-time codes from secrets, so a routing mistake
is a security fault, not a cosmetic one: the wrong algorithm would silently produce a valid-looking
but wrong code. Three things keep that from being possible.

1. The registration key is the configuration type itself, so a lookup cannot reach another
   algorithm's entry.
2. A configuration with no entry fails loudly instead of falling back to a blank or placeholder
   code, and no failure carries the secret (FR-009), because `Secret` redacts itself and
   `SecretTest` proves it.
3. The narrowing inside each registration is a checked downcast from `OtpConfig` to its subtype,
   which throws rather than mis-reads if it were ever wrong. It cannot be, because the key
   guarantees the type — see [research.md](./research.md) Decision 2.

Nothing here touches a secret's storage, logging, or transport. `Secret` is passed through
unchanged, exactly as today.
