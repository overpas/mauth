# 0028. Google sign-in per platform

- Status: accepted
- Date: 2026-11-19
- Feature: google-drive-sync

## Context

- The sign-in of the platform asks only for access to the data of mAuth in Drive (the app data
  folder scope), and the screen shows the e-mail of the account. Source: user (criteria 3, 4).
- A sign-in again uses the same account. Source: user (criterion 16).
- To turn sync off never removes the access of mAuth, so the other devices go on syncing. Source:
  user (criterion 12).
- Android has the Play services authorization API. iOS has a Google SDK that needs a Swift bridge.
  Desktop has no Google SDK. Source: external: Google Identity SDKs.

## Decision

Android uses the Play services authorization client. iOS and desktop share one Kotlin OAuth flow
with PKCE and token refresh: iOS opens the system web authentication session, desktop opens the
system browser and listens on a loopback port.

## Invariants

- The sign-in asks for the app data folder scope and the identity scopes for the e-mail, and for no
  other scope. Source: user (criterion 3). Enforced by: `GoogleOAuthSignInTest` "sign in asks for
  the app data scope with a proof key".
- A sign-in without the app data folder scope is no access and keeps no token. Source: user
  (criterion 3). Enforced by: `GoogleOAuthSignInTest` "sign in without the Drive permission is no
  access and keeps no token", `AuthorizationAccessTokenTest`
  "aResultWithoutTheDrivePermissionIsNoAccess".
- The shared flow uses PKCE. Why: an installed app cannot keep a client secret, so the code
  exchange must prove that it comes from the same client. Source: external: Google OAuth for
  installed apps, RFC 7636. Enforced by: `GoogleOAuthSignInTest` "sign in exchanges the code with
  the verifier of the challenge", `PkceTest` "challenge of the verifier of RFC 7636 matches its
  example".
- Android keeps no Google token; Play services keeps and renews it. iOS and desktop keep the
  refresh token only in the secure storage of the platform: the Keychain on iOS and the operating
  system keychain on desktop (ADR 0029). Why: the tokens give access to the Drive of the user.
  Source: user (business spec, security and privacy; decision board, Google sign-in).
  Enforced by: `SecureRefreshTokenStoreTest` "the token is written under its key in the storage of
  the Google account".
- The end of a session forgets the account and its token on this device only. It never revokes the
  access. Why: a revoke makes the tokens of all clients of the project invalid, so the other
  devices stop syncing. Source: user (criterion 12), external: Google OAuth.
  Enforced by: `DefaultOAuthSessionTest` "the end of the session forgets the refresh token"; none
  for the revoke.
- An Android sign-in with no account shows the account picker. Why: the access stays after a turn
  off, so without the picker Play services signs in the last account with no question. Source:
  user (this decision), external: Play services. Enforced by: `AuthorizationRequestsTest`
  "aRequestWithNoAccountAsksToPickOne".
- A sign-in again for a known account accepts only that account. Source: user (criterion 16).
  Enforced by: `GoogleOAuthSignInAgainTest` "sign in again with another account is an unknown
  failure and keeps no token".
- iOS gets the answer of the sign-in on the reversed client id URL scheme. Why: Google sends the
  answer for an iOS client only to that scheme. Source: external: Google OAuth for iOS.
  Enforced by: none.

## Left to code

The shape of the sign-in contract (it starts with a step: the platform needs the consent of the
user on the screen, or the account is signed in), the library coordinates, the refresh timing and
the way the e-mail is read.

## Alternatives

- The GoogleSignIn Swift package on iOS: a Swift bridge, a new package and a third sign-in code to
  test.
- One browser flow on all platforms: no native Android account picker, which criterion 3 implies,
  and Android then keeps the tokens and catches the redirect itself.
- A revoke at the end of a session: Google makes the tokens of all clients of the project invalid,
  so the other devices of the user lose the access.

## Consequences

- Google Cloud needs three OAuth clients: Android (package and SHA-1), iOS and desktop.
- iOS and desktop share token refresh and its tests.
- After a turn off, mAuth stays in the list of apps with access in the Google account.
