# 0029. Desktop keeps the Google token in the OS keychain

- Status: accepted
- Date: 2026-11-19
- Feature: google-drive-sync

## Context

The spec keeps the sign-in tokens in the secure storage of the platform. Desktop has no secure
storage today, and it syncs only at start, so it must keep a refresh token.

## Decision

Desktop stores the refresh token with java-keyring: the macOS Keychain, the Windows Credential
Manager or the Linux Secret Service.

## Alternatives

- A file with owner-only permissions in the app data folder: any process of the user can read it.

## Consequences

- A Linux desktop with no Secret Service cannot keep the token; sync then shows the "Sign in again"
  error.
- java-keyring does not tell a missing token from a locked keychain, so both show the "Sign in again"
  error. A locked keychain does not delete the token.
