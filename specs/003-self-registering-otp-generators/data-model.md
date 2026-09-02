# Data Model: Self-Registering OTP Generators

This feature changes how an algorithm is reached. It adds no stored data, no serialized form, and
no state machine. The entities below are code constructs.

## OtpGenerator

Existing, public, in `core/otp/src/commonMain/kotlin/by/overpas/mauth/core/otp/OtpGenerator.kt`.

| Aspect | Before | After |
|---|---|---|
| Declaration | `interface OtpGenerator<in Config>` | `fun interface OtpGenerator<in Config>` |
| Member | `generate(config: Config): String` | unchanged |

The only change is `fun`, which enables the SAM lambdas the registrations use. Contravariance is
kept: it is what makes `OtpGenerator<OtpConfig>` usable as the registry's value type while the
concrete generators stay narrowly typed.

## Algorithm registry

The collection the dispatcher looks up in. Not a declared type — it is the
`Map<KClass<*>, OtpGenerator<OtpConfig>>` Metro assembles from the `@IntoMap` providers.

| Aspect | Value |
|---|---|
| Key | `KClass` of the `OtpConfig` subtype, from `@ClassKey` |
| Value | An adapter that narrows the configuration and delegates to that algorithm's generator |
| Population | `@Provides @IntoMap @ClassKey(...)` in `OtpBindingContainer`, one per algorithm |
| Miss | `getValue` throws, and the message names the key (FR-003) |
| Duplicate key | Rejected as `[Metro/DuplicateMapKeys]`, **verified by experiment**. It fires where the consuming graph is generated — `shared/.../di/AppGraph.kt` — not when `core:otp` compiles, so a duplicate added here surfaces only once `:shared` is built |

## DispatchingCommonOtpGenerator

Existing, `internal`, in
`core/otp/src/commonMain/kotlin/by/overpas/mauth/core/otp/CommonOtpGenerator.kt`.

| Before | After |
|---|---|
| Takes `OtpGenerator<HotpConfig>` and `OtpGenerator<TotpConfig>`, told apart by `@Hotp` / `@Totp` | Takes the registry |
| `when` over `OtpConfig`, one branch per algorithm | One lookup, then delegation. No branch over configuration types; the only conditional is the dispatcher enforcing its own invariant |

## Unchanged

`CommonOtpGenerator`, `OtpConfig` and its two subtypes, `HotpGenerator`, `TotpGenerator`, `Secret`,
`HashingAlgorithm` and `OtpType` all keep their present shape. FR-004 requires the produced codes
to be identical, and none of these is why the dispatcher branches.

`@Hotp` and `@Totp` also stay. They still disambiguate the two typed generator providers, and
`TotpGenerator` injects `@Hotp` directly — it builds a `HotpConfig` from the current time and
delegates, which is genuine logic, not a branch.
