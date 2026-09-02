# Implementation Plan: Testable Root Child Factory

**Branch**: `spec-kit-adoption` | **Date**: 2026-09-02 | **Spec**: [spec.md](./spec.md)

**Input**: Feature specification from `/specs/002-testable-root-child-factory/spec.md`

## Summary

`DefaultRootChildFactory` cannot be unit tested because it calls `createGraphFactory` for three
feature graphs inline, so constructing it drags in the whole application graph. The fix moves each
`createGraphFactory` call into a builder that registers itself into a keyed collection, and has the
factory look up and delegate with no branch of its own. Both destinations then become testable with
a map of fakes in `commonTest`.

## Technical Context

**Language/Version**: Kotlin Multiplatform, as pinned by `gradle/libs.versions.toml`

**Primary Dependencies**: Metro for dependency injection, Decompose for navigation. No new
dependency is introduced; Principle IV requires each to be justified against writing the code
directly, and nothing here needs one.

**Storage**: N/A — this feature moves construction, touching no data.

**Testing**: `kotlin.test` in `shared/src/commonTest`, run by `./gradlew :shared:jvmTest`.

**Target Platform**: Android, iOS and desktop through the shared module.

**Project Type**: Multiplatform application, `shared` module only.

**Performance Goals**: The shared common test suite stays under 30 seconds (SC-002).

**Constraints**: No behaviour change (FR-005). Both end-to-end suites must pass unedited.

**Scale/Scope**: Two root destinations today, `MainMenu` and `AddManual`; the design must absorb
the third without edits to the selecting construct.

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Principle | Gate | Verdict |
|---|---|---|
| I. Naming | Names state intent, within their word ranges, no context restated | PASS — `RootChildBuilder`, `childBuilders`, `build` |
| II. Encapsulation | A caller is not made responsible for checking | PASS — the factory writes no check; the collection fails on its own behalf |
| III. Isolation | Narrowest visibility that compiles | PASS — every new declaration is `internal`; nothing new is public |
| IV. Simplicity | An abstraction needs two live implementations or call sites | PASS — `RootChildBuilder` has two real implementations from the start |
| V. Reusability | Widest scope its meaning allows | PASS — everything lands in `commonMain`; no platform source set is touched |
| VI. Scalable Dependency Growth | Collaborators sharing a type arrive as a collection; no branch that only picks a collaborator | PASS — one collection, one lookup, no `when` anywhere in the factory |
| VII. Component Modularity | One purpose per module, acyclic | PASS — `shared` only, no new module, no new edge |
| VIII. Testability | The change arrives with a test that fails without it | PASS — FR-007 requires exactly this |
| IX. Verifiable Completeness | Every requirement names a command | PASS — FR-001 to FR-007 each name one |
| X. Clean Change | No new warnings, nothing orphaned | PASS — the old `when` is deleted in the same change |
| XI. Security | No secret path touched, no surface widened | PASS — navigation construction only; nothing reads a secret |

Post-design re-check: this table is the third pass, and the first two were both wrong. Pass one
proposed this registry but recorded a false Principle II deviation for it. Pass two dropped the
registry after `/speckit-analyze` argued Principle VI blesses the existing `when`; that reading held
only while the branches still contained logic, and the refactor emptied them. The table above
describes what was built. No principle needs a note.

## Project Structure

### Documentation (this feature)

```text
specs/002-testable-root-child-factory/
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
shared/src/
├── commonMain/kotlin/by/overpas/mauth/
│   ├── DefaultRootChildFactory.kt      # loses the when, gains a registry lookup
│   └── di/
│       ├── RootChildBuilder.kt         # new: the one builder type
│       └── AppGraphProviders.kt        # gains the two @IntoMap providers
├── commonTest/kotlin/by/overpas/mauth/
│   └── DefaultRootChildFactoryTest.kt  # new: both destinations, plus the miss
└── uiTest/kotlin/by/overpas/mauth/
    └── FakeDefaultRootChildFactory.kt  # unchanged — already fakes the interface
```

**Structure Decision**: The builder type lands in `shared/src/commonMain/kotlin/by/overpas/mauth/di/`
beside the other graph wiring, because that is what it is. `RootChildFactory` and its fake in
`uiTest` are untouched: the interface is already right, and only its default implementation is the
problem.

## Complexity Tracking

No principle needs a deviation note. The design adds one `fun interface` and two provider
functions, and removes a branch from the factory entirely.

**What it costs.** The compiler no longer forces a new configuration to be handled, because no
exhaustive `when` remains to break. A forgotten registration fails when the destination is opened,
with its name in the message, instead of at compile time. That is the price Principle VI's
registration model charges, and VI charges it knowingly for a kind that grows.
