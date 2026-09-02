# Contract: Registering an OTP algorithm

Internal to `core:otp`. The audience is a maintainer adding an algorithm.

## Steps

1. Add a subtype to `OtpConfig` carrying that algorithm's parameters.
2. Add a generator implementing `OtpGenerator<YourConfig>`.
3. Add one `@Provides @IntoMap @ClassKey(YourConfig::class)` function in `OtpBindingContainer`
   returning an `OtpGenerator<OtpConfig>` that narrows and delegates.

`DispatchingCommonOtpGenerator` is not edited. That is the whole point of the feature.

## What this contract does not cover

Steps 1 to 3 make the algorithm *reachable*. They do not make it storable or selectable. A third
algorithm still needs:

- a constant in `OtpType`,
- four edits in `core/db/.../OtpEntryMapper.kt` so an entry round-trips through the database,
- a branch in the add-manually screen so a user can choose it.

Those are outside this feature by decision. Read this contract as "how an algorithm joins the
dispatcher", not "how an algorithm is added to the app".

## Rules for a registration

- One registration per configuration type. Metro rejects a duplicate key at graph generation, so
  two algorithms cannot claim one configuration.
- The adapter MUST narrow with a checked cast to its own configuration type and delegate. It MUST
  NOT branch, and it MUST NOT inspect the configuration for any other purpose.
- The typed generator stays narrowly typed. Only the adapter is widened to `OtpGenerator<OtpConfig>`.

## Failure

A configuration with no registration fails at lookup, and the message names it. For a
security-relevant value, failing is correct: a fallback or a blank code would hide a wiring bug
behind something that looks like a real code.
