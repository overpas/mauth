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
- A sign-in starts with a step: the platform needs the consent of the user on the screen, or the
  account is signed in. A sign-in without the scope of the app data folder is no access.
- The end of a session only forgets the account on this device. It never revokes the access.
- Android asks for the account picker when it signs in with no account, because the access stays.

## Alternatives

- The GoogleSignIn Swift package on iOS: a Swift bridge, a new package and a third sign-in code.
- One browser flow on all platforms: no native Android account picker, and Android keeps tokens.
- A revoke at the end of a session: Google makes the tokens of all clients of the project invalid, so
  the other devices of the user lose the access.

## Consequences

- Google Cloud needs three OAuth clients: Android (package and SHA-1), iOS and desktop.
- iOS and desktop share token refresh and its tests.
- After a turn off, mAuth stays in the list of apps with access in the Google account.
