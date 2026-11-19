# 0028. Google sign-in per platform

- Status: accepted
- Date: 2026-11-19
- Feature: google-drive-sync

## Context

Sync needs access to the Drive app data folder (`drive.appdata`) and the account e-mail. Android has
the Play services authorization API. iOS has a Google SDK that needs a Swift bridge. Desktop has no
SDK.

## Decision

- Android: the Play services `AuthorizationClient` (`play-services-auth`). mAuth stores no tokens;
  Play services renews them.
- iOS and desktop: one shared Kotlin OAuth flow with PKCE and refresh. iOS opens
  `ASWebAuthenticationSession` with the reversed client id scheme; desktop opens the system browser
  and listens on a loopback port. The refresh token is kept in the Keychain on iOS and in the
  operating system keychain on desktop (ADR 0029).

## Alternatives

- The GoogleSignIn Swift package on iOS: a Swift bridge, a new package and a third sign-in code.
- One browser flow on all platforms: no native Android account picker, and Android keeps tokens.

## Consequences

- Google Cloud needs three OAuth clients: Android (package and SHA-1), iOS and desktop.
- iOS and desktop share token refresh and its tests.
