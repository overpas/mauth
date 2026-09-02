# Research: Self-Registering OTP Generators

## Decision 1 — Registry shape

**Decision**: `Map<KClass<*>, OtpGenerator<OtpConfig>>`, filled by Metro
`@Provides @IntoMap @ClassKey`, looked up with `getValue(config::class)`.

**Rationale**: Principle VI requires collaborators that share a type to "arrive as one collection
that the construct iterates or looks up in". This is the project's established idiom: eleven intent
handlers are bound this way in
`feature/add/manual/src/commonMain/kotlin/by/overpas/mauth/feature/add/manual/di/AddManualBindings.kt`
and consumed as a map in `core/arch/src/commonMain/kotlin/by/overpas/mauth/core/arch/mvi/DispatchingHandlerExecutor.kt:19`.
`specs/002` adopted the same shape for root children, so both dispatchers in the codebase now read
alike, which is Principle V applied to structure rather than to code.

**Alternatives considered**:
- *A `Set` iterated with `firstNotNullOfOrNull`.* Principle VI permits iteration, and it needs no
  key. Rejected: it turns an O(1) lookup into a scan, and every member gains a second
  responsibility — deciding whether it applies — which Principle II would rather keep in one owner.
- *Keeping the `when` and injecting the two generators.* This is what the code does now. It is the
  shape Principle VI names wrong once the branches hold no logic of their own.

## Decision 2 — Getting past contravariance without an unchecked cast

**Decision**: Each registration wraps its typed generator in an adapter that narrows the
configuration where the concrete type is still known:

```kotlin
OtpGenerator<OtpConfig> { config -> hotpGenerator.generate(config as HotpConfig) }
```

**Rationale**: `OtpGenerator<in Config>` is contravariant, so `OtpGenerator<HotpConfig>` is **not**
a subtype of `OtpGenerator<OtpConfig>` — the relation runs the other way. A registry therefore
cannot hold the concrete generators directly. The adapter solves it at the only point where the
type is statically known: the registration, which sits directly beside the `@ClassKey` that
justifies it.

`config as HotpConfig` narrows `OtpConfig` to one of its subtypes. That is a **checked** downcast
that Kotlin verifies at runtime; it is not an unchecked generic cast, so it needs no
`@Suppress` and raises no warning. Principle X's suppression rule therefore never comes into play.
The `@ClassKey` guarantees the cast cannot fail, and if it somehow did it would throw rather than
produce a wrong code — which is the behaviour Principle XI wants from a security-relevant path.

**Alternatives considered**:
- *Store `OtpGenerator<*>` and cast at the lookup.* Rejected: that cast **is** unchecked, needs a
  suppression, and puts the unsafety in the dispatcher where it is furthest from the evidence that
  makes it safe.
- *Give `OtpGenerator` a `configType` property and self-describe.* Rejected: it adds a member to a
  public interface for the registry's benefit, and the `@ClassKey` already carries that fact.

## Decision 3 — `OtpGenerator` becomes a `fun interface`

**Decision**: Add `fun` to the existing declaration.

**Rationale**: The adapters in Decision 2 are single-method lambdas, which requires SAM conversion.
The change is source-compatible: `HotpGenerator` and `TotpGenerator` implement the interface as
classes and are untouched.

**Alternatives considered**:
- *A named adapter class per algorithm.* Rejected: two extra types for two one-line lambdas, which
  Principle IV calls the more complex construction.

## Decision 4 — Behaviour on a missing registration

**Decision**: `getValue` throws `NoSuchElementException`, whose message names the missing key.

**Rationale**: FR-003 requires the failure to name the configuration, and the standard library's
message does. `DispatchingHandlerExecutor` instead ignores a miss with `?.`, which is right for an
intent nothing handles and wrong here: a code must be produced or the request must fail. Returning
a blank or a fallback code would be the worst outcome for a security-relevant value.

## Decision 5 — What this feature does not fix

**Decision**: Leave `OtpType`, `OtpEntryMapper`, and the add-manually screen alone.

**Rationale**: Adding a third algorithm still edits all three — `OtpType` gains a constant,
`core/db/src/commonMain/kotlin/by/overpas/mauth/core/db/OtpEntryMapper.kt` has four sites
(lines 21, 28, 58-59, 64-65), and the add-manually screen branches on `OtpType`. So this feature
does **not** deliver Principle VI's promise that "adding one MUST touch only that member and the
single place it registers"; it delivers that promise for the dispatcher alone. Recorded plainly in
the spec's Assumptions rather than left for a reader to discover.
