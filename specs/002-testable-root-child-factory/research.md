# Research: Testable Root Child Factory

This file was rewritten twice. Both earlier positions are recorded in Decision 1, because the
reasoning that produced them is the reason to trust the third.

## Decision 1 — Shape of the seam

**Decision**: One `RootChildBuilder` interface, with each destination's builder registered into a
`Map<KClass<*>, RootChildBuilder>` by Metro `@Provides @IntoMap @ClassKey`. The factory looks up
and delegates. It holds no branch.

**Rationale**: Principle VI requires that "collaborators that share a type MUST arrive as one
collection that the construct iterates or looks up in, never as N named parameters selected by a
branch", and that a member "MUST join by registering itself". Root destinations are a kind that
grows, so the rule reaches them. This is also the project's established idiom: eleven intent
handlers are bound the same way in
`feature/add/manual/src/commonMain/kotlin/by/overpas/mauth/feature/add/manual/di/AddManualBindings.kt`,
and consumed as `Map<KClass<*>, IntentHandler<...>>` in
`core/arch/src/commonMain/kotlin/by/overpas/mauth/core/arch/mvi/DispatchingHandlerExecutor.kt:19`.

**Rejected — keep the `when`, inject one builder per destination as a named parameter.** This was
the second position, chosen after `/speckit-analyze` argued Principle VI blesses a `when` "where
each branch holds distinct logic". That reading was right about the *original* code, whose branches
each constructed a different graph. It stops being true the moment that logic moves into builders:
the branches then hold nothing, and VI calls such a `when` wrong "where it only picks a collaborator
behind a shared interface". Giving each builder a distinct type name evaded VI's shared-type clause
without changing what the `when` does — a workaround, which the constitution's Governance section
forbids outright.

**Rejected — the same registry, justified by a Principle II deviation.** This was the first
position. It reached the right design through a wrong argument, treating the lookup as a Principle
II violation needing a note. See Decision 2.

## Decision 2 — Principle II and the lookup

**Decision**: No deviation is needed. `childBuilders.getValue(config::class)` is compliant.

**Rationale**: Principle II forbids making *a caller* responsible for checking an invalid value.
The factory writes no check — no null test, no branch, no message of its own. The collection fails
on its own behalf, which is the owner holding its invariant rather than the caller re-checking it.
The earlier reading assumed an explicit `checkNotNull` in the factory, which is what made this look
like a violation.

## Decision 3 — Behaviour on a miss

**Decision**: `getValue` throws `NoSuchElementException`, whose message names the missing key.

**Rationale**: FR-004 requires the failure to name the destination, and the standard library's
message does. `DispatchingHandlerExecutor` instead ignores a miss with `?.`, which is right for an
intent nothing handles and wrong here: `createChild` must return a child, and a missing destination
is a wiring bug, not an optional event.

## Decision 4 — Where the `createGraphFactory` calls go

**Decision**: Into the registered builder lambdas, provided from `AppGraphProviders`.

**Rationale**: `createGraphFactory` is a Metro compile-time intrinsic that builds a real graph; it
is the one thing that cannot be faked. Principle VIII permits this shape — logic lives where
`commonTest` can reach it, and what cannot be tested stays thin enough to need no test of its own,
the treatment the project already gives `expect`/`actual` declarations.
