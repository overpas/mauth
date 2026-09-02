# Secrets are unencrypted at rest

**Opened**: 2026-09-03
**Constraint**: Target Platform Constraints, `.specify/memory/constitution.md`
**Status**: open

## The gap

The constitution requires secrets to be held in an encrypted store whose key lives in the target
platform's secure store — the keystore on Android, the keychain on iOS. The code does not do this.
Secrets are held unencrypted at rest on all three targets.

`README.md` states the same, so this is known rather than newly discovered: "They are held
unencrypted at rest on all three targets; encrypting them, keyed by the platform secure store, is
tracked work and is not yet done."

## Why it is recorded here

Principle XI allows a protection the code does not yet meet to be carried as tracked debt, but
Principle X's reasoning about untracked `TODO`s applies equally to an untracked constraint gap: a
debt nobody records is a comment, not a debt. This file is what makes "tracked" true.

## The rule while it is open

A change MAY leave the gap open. A change MUST NOT deepen it — no new code path may write a secret
to a store weaker than the one it already uses, and no new secret may be introduced without stating
where it rests.

## What would close it

An encrypted store per target, keyed by the platform secure store, with the desktop answer stated
explicitly since desktop has no equivalent. That is a feature, and under this project's
Flow-Forward model it opens its own `specs/` directory. Closing it means deleting this file in the
same change.

## Evidence

- `README.md`, Security section
- `core/db/src/commonMain/kotlin/by/overpas/mauth/core/db/` — the entry store, no encryption layer
- `core/otp/src/commonMain/kotlin/by/overpas/mauth/core/otp/Secret.kt` — the secret as held
