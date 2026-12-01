# 0037. The lock hides the UI

- Status: accepted
- Date: 2026-11-27
- Feature: biometric-auth

## Context

- The accounts database is encrypted, and its key is in the secure storage of the platform.
  Source: user (decision board).
- Google Drive sync reads the database in the background on Android and iOS while mAuth is not open
  (ADR 0030), and it works as before while the lock is on. Source: user (spec edge cases).

## Decision

The lock is a UI gate. The flag that tells whether the lock is on is in the secure storage of the
platform. The lock screen and the confirmation prompts cover the UI; the database key and its
storage stay as they are.

## Invariants

- The database key does not depend on the prompt. Why: a key behind the prompt stops background
  sync, and a lost key loses all accounts. Source: user (decision board).
  Enforced by: none.
- On a platform with the lock, a failed read of the flag counts as lock on. Why: a storage error
  must not open mAuth with no prompt. Source: user (security and privacy). Enforced by:
  `DefaultAppLockTest` "the lock is locked at start when the flag cannot be read".
- The flag is the only lock data that mAuth keeps. The fingerprint, the face and the device PIN
  stay with the system. Source: user (security and privacy). Enforced by: `LockSettingsTest` "the
  flag is written under its key in the storage of the lock".

## Left to code

The storage name, the key and the format of the flag.

## Alternatives

- A database key that needs the prompt: background sync can no longer open the database, turning
  the lock on and off migrates the key, and a lost key loses all accounts.

## Consequences

- Background sync works while mAuth is locked.
- A device with root or a debugger can skip the lock screen; the database stays encrypted at rest
  as before.
