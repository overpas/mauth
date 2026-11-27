# 0029. Desktop keeps the Google token in the OS keychain

- Status: accepted
- Date: 2026-11-19
- Feature: google-drive-sync

## Context

- The sign-in tokens stay in the secure storage of the platform. Source: user (business spec,
  security and privacy).
- Desktop had no secure storage before this feature. Source: measured: 2026-11-19.
- Desktop syncs only when mAuth starts, so without a stored refresh token the browser sign-in opens
  at each start. Source: user (criterion 4).

## Decision

Desktop stores the refresh token in the keychain of the operating system through java-keyring: the
macOS Keychain, the Windows Credential Manager or the Linux Secret Service.

## Invariants

- The desktop refresh token is only in the keychain of the operating system, never in a file, in
  the database or in logs. Why: any process of the user can read a file. Source: user (business
  spec, security and privacy; decision board, desktop token storage). Enforced by:
  `TokenResponseTest` "the text form of a token response holds no token" for the logs; none for the
  place of storage.
- A token that cannot be read is no access, and mAuth does not delete it. Why: java-keyring does not
  tell a missing token from a locked keychain, and a delete on a locked keychain loses a valid
  sign-in. Source: user (this decision), external: java-keyring. Enforced by:
  `DefaultOAuthSessionTest` "a token that cannot be read is no access and is kept".

## Left to code

The library coordinates and the shape of the secure storage contract.

## Alternatives

- A file with owner-only permissions in the app data folder: any process of the user can read it,
  and it breaks the spec sentence about secure storage.

## Consequences

- A new library on desktop.
- A Linux desktop with no Secret Service cannot keep the token; sync then shows the "Sign in again"
  error.
- A missing token and a locked keychain both show the "Sign in again" error.
