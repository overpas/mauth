# 0026. Modules of Google Drive sync

- Status: accepted
- Date: 2026-11-19
- Feature: google-drive-sync

## Context

- Sync needs HTTP, Google sign-in and Drive calls, a backup format with a merge, background work on
  Android, iOS and desktop, and one screen. Source: user (business spec).
- Other clouds are out of scope. Source: user (business spec, scope).
- The user fixed the split: a network module for the HTTP client and the transport errors only, a
  Google module for the sign-in and the Drive calls, a sync module for the backup format, the merge
  and the run, a work module for the scheduler, and a feature module for the screen. Source: user
  (decision board, modules).

## Decision

Sync uses general core modules for the network, Google, secure storage, serialization (ADR 0031)
and background work (ADR 0030), a sync module for the backup format, the merge and the run, and a
feature module for the screen and its sheets. The sync module depends on the Google module and calls
its Drive API directly, with no remote backup interface between them.

## Invariants

- The network module knows nothing about Google. Why (inferred): the HTTP client and its error
  mapping stay usable for other services and testable alone. Source: user (decision board,
  modules). Enforced by: none.
- The accounts feature gets only a way to open the sync screen, and the app shell only a root
  destination and the start of the scheduler. Neither knows about the sync run. Why (inferred): a
  change of the sync run must not change the accounts feature or the shell. Source: user (decision
  board, modules). Enforced by: none.
- The work module knows no sync or feature module; it uses only the dispatcher qualifiers of the
  project (ADR 0030). Why: the scheduler serves any background work, not only sync. Source: user
  (decision board, modules). Enforced by: none.

## Left to code

The module names and paths, the package layout, the test-tag and UI-test companion modules of the
feature, which modules use the secure storage, and the exact members of each module contract. The
feature takes the sign-in from the Google module, and a read-only overview, the switch, the request
to sync now and the deletion of the backup from the sync module.

## Alternatives

- The sync module declares a remote backup interface that the Google module implements: an
  interface with one implementation, for other clouds that are out of scope, and the Google module
  then depends on sync types.

## Consequences

- A second cloud later needs a refactor of the sync module.
- Each module has one reason to change and can be tested alone.
