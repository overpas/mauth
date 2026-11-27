# 0032. Google client ids from local.properties

- Status: accepted
- Date: 2026-11-19
- Feature: google-drive-sync

## Context

- iOS and desktop need OAuth client ids in the code; desktop also needs a client secret that Google
  does not treat as secret for installed apps. Android needs no id in the code, only the package
  and the SHA-1 in Google Cloud. Source: external: Google OAuth.
- iOS needs the reversed client id as a URL scheme of the app. Source: external: Google OAuth for
  iOS.
- Tests and E2E runs never reach Google, so a build without the ids must still work. Source: user
  (decision board, client ids).

## Decision

`local.properties` holds `google.clientId.ios`, `google.clientId.desktop` and
`google.clientSecret.desktop`, and the build generates them into code. The iOS URL scheme takes the
same client id from `GOOGLE_IOS_CLIENT_ID_PREFIX` in the local Xcode configuration.

## Invariants

- No client id and no client secret is in git. Why: the desktop secret in git triggers secret
  scanning alerts. Source: user (decision board, client ids). Enforced by: none.
- A build with missing keys works and gives empty values; the sign-in then fails as "access not
  given" and opens no browser. Why: tests, E2E runs and new machines build without the keys.
  Source: user (decision board, client ids). Enforced by: `GoogleOAuthSignInTest` "sign in with no
  client id is no access and opens no browser".
- The key names in `local.properties` and the Xcode configuration stay the same across versions.
  Why: a rename makes the files on existing machines give empty client ids, so the sign-in fails
  until each machine is set up again. Source: user (doc review). Enforced by: none.

## Left to code

The build plugin and the task that generate the code, and the package of the generated code.

## Alternatives

- Committed values: the desktop secret in git triggers secret scanning alerts.

## Consequences

- Each machine that builds a release needs the keys. A new worktree gets `local.properties` through
  `.worktreeinclude`.
- The local Xcode configuration is a second place for the iOS client id. A new worktree gets it only
  when `.worktreeinclude` names it.
