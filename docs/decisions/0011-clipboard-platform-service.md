# 0011. Clipboard as a platform service

- Status: accepted
- Date: 2026-10-07
- Feature: accounts-screen

## Context

Tap to copy puts a sign-in code on the clipboard. Android 13 and later can hide a sensitive clip in
the system preview and shows its own "copied" confirmation; iOS can keep a pasteboard item off other
devices. Whether the app shows its own "code copied" message depends on the platform.

## Decision

`:core:platform` holds a `SecureClipboard` interface with `copy(text)` and
`showsSystemConfirmation`, and Android, iOS and desktop implementations contributed to `AppScope`.
Android marks the clip sensitive, iOS writes a local-only item, desktop uses the AWT system
clipboard. A store handler of the feature copies through it and decides on the app message from
`showsSystemConfirmation`.

## Alternatives

- Compose clipboard called from the UI: the platform flags and the message rule would live in UI
  code, which the architecture forbids.

## Consequences

- Handlers test the copy rule with a fake clipboard.
- The clipboard is not cleared automatically.
