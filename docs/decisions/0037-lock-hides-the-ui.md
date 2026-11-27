# 0037. The lock hides the UI

- Status: accepted
- Date: 2026-11-27
- Feature: biometric-auth

## Context

The accounts database is encrypted, and its key is in the secure storage of the platform. Google
Drive sync reads the database in the background on Android and iOS while mAuth is not open (ADR
0030).

## Decision

The lock is a UI gate. Whether the lock is on is a flag in the secure storage of the platform. The
lock screen and the confirmation prompts cover the UI; the database key and its storage do not
change.

## Alternatives

- A database key that needs the prompt: background sync can no longer open the database, turning
  the lock on and off migrates the key, and a lost key loses all accounts.

## Consequences

- Background sync works while mAuth is locked.
- A device with root or a debugger can skip the lock screen; the database stays encrypted at rest
  as before.
- A failed read of the flag counts as lock on, so a storage error never opens mAuth without the
  prompt.
