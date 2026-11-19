# 0032. Google client ids from local.properties

- Status: accepted
- Date: 2026-11-19
- Feature: google-drive-sync

## Context

iOS and desktop need OAuth client ids in the code; desktop also a client secret that Google does not
treat as secret. Tests never reach Google.

## Decision

`local.properties` holds `google.clientId.ios`, `google.clientId.desktop` and
`google.clientSecret.desktop`. A Gradle task of `:core:google` generates a Kotlin object with them.
Missing keys give empty values, and sign-in then fails as "access not given". The iOS URL scheme is
set in the iOS app from the same value.

## Alternatives

- Committed values: the desktop secret in git triggers secret scanning alerts.

## Consequences

- Each machine that builds a release needs the keys; worktrees get them through `.worktreeinclude`.
