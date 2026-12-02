# 0012. Clipboard as a platform service

- Status: accepted
- Date: 2026-10-07
- Feature: accounts-screen

## Context

- Tap to copy puts a sign-in code on the clipboard. Whether the app shows its own "code copied"
  message depends on the platform. Source: user (accounts-screen criterion 5).
- Android 13 and later can hide a sensitive clip in the system preview and shows its own "copied"
  confirmation. Source: external: Android clipboard.
- iOS can keep a pasteboard item off other devices. Source: external: iOS pasteboard.
- The UI holds no logic, and only a store handler touches the outside world. Source: user
  (architecture reference, section Feature).

## Decision

The platform module holds a clipboard service that copies a text and tells whether the system
shows its own confirmation, with one implementation per platform in the app graph. A store handler
of the feature copies through it and decides on the app message from that flag.

## Invariants

- Android marks the copied clip sensitive. Why: the system preview must hide the digits. Source:
  user (accounts-screen spec Security and privacy). Enforced by: `AndroidSecureClipboardTest`
  "copiedClipIsMarkedSensitive".
- iOS writes a local-only item. Why: the code must not go to other devices. Source: user
  (accounts-screen spec Security and privacy). Enforced by: none.
- Android reports a system confirmation; iOS and desktop report none, so the app shows its own
  message there. Source: user (accounts-screen criterion 5). Enforced by:
  `AndroidSecureClipboardTest` "systemShowsItsOwnConfirmation", `IosSecureClipboardTest` "the app
  shows its own confirmation", `JvmSecureClipboardTest` "the app shows its own confirmation",
  `OnAccountClickHandlerTest` "the copied notification is published when the platform shows no
  confirmation", "no notification is published when the platform shows its own confirmation".
- The clipboard is not cleared automatically. Source: user (accounts-screen spec Scope).
  Enforced by: none.

## Left to code

The names and the shape of the service, how each platform binds it, and which clipboard the
desktop uses.

## Alternatives

- Compose clipboard called from the UI: the platform flags and the message rule would live in UI
  code, which the architecture forbids.

## Consequences

- Handlers test the copy rule with a fake clipboard.
