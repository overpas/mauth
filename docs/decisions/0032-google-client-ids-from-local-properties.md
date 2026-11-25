# 0032. Google client ids from local.properties

- Status: accepted
- Date: 2026-11-19
- Feature: google-drive-sync

## Context

iOS and desktop need OAuth client ids in the code; desktop also a client secret that Google does not
treat as secret. Tests never reach Google.

## Decision

`local.properties` holds `google.clientId.ios`, `google.clientId.desktop` and
`google.clientSecret.desktop`. A convention plugin registers the task that generates a Kotlin
object with them, and `:core:google` sets its package. Missing keys give empty values, and sign-in
then fails as "access not given". The iOS URL scheme comes from `GOOGLE_IOS_CLIENT_ID_PREFIX` in the
local Xcode configuration, which holds the same client id.

## Alternatives

- Committed values: the desktop secret in git triggers secret scanning alerts.

## Consequences

- Each machine that builds a release needs the keys; worktrees get them through `.worktreeinclude`.
- The local Xcode configuration is a second place for the iOS client id, and worktrees do not get it.
