# 0026. Modules of Google Drive sync

- Status: accepted
- Date: 2026-11-19
- Feature: google-drive-sync

## Context

Google Drive sync needs HTTP, Google sign-in and Drive calls, a backup format with a merge,
background work on three platforms, and one screen. The sync module must stay small, and the
accounts feature and the app shell must not know about the sync run.

## Decision

- `:core:network`: one HTTP client and the mapping of transport errors. It knows nothing about
  Google.
- `:core:google`: the Google sign-in per platform, the session of the signed-in account and the Drive
  REST calls, on `:core:network`.
- `:core:storage`: the secure storage of the platform for a small secret, behind one contract in
  common code; `:core:db` and `:core:google` use it.
- `:core:serialization`: the JSON codec of the app (ADR 0031).
- `:core:work`: the background work interface and one scheduler per platform. It depends only on
  `:core:arch`, for the dispatcher qualifiers (ADR 0030).
- `:core:sync`: the backup format, the merge and the sync run. It depends on `:core:google` and
  calls its Drive API directly, and on `:core:db` and `:core:work`.
- `:feature:sync` with `tags` and `ui-test`: the "Google Drive sync" screen and its sheets. It depends
  on `:core:google` only for the sign-in, and on `:core:sync` for a read-only overview, the switch,
  the request to sync now and the deletion of the backup.
- `:feature:accounts` gets one navigator method for the menu item; `:shared` adds one root
  destination and starts the scheduler. Neither knows about the sync run.

## Alternatives

- `:core:sync` declares a remote backup interface that `:core:google` implements: an interface with
  one implementation, for other clouds that are out of scope.

## Consequences

- A second cloud later needs a refactor of `:core:sync`.
- Each module has one reason to change and can be tested alone.
