# 0022. Escape is back on desktop

- Status: accepted
- Date: 2026-10-30
- Feature: add-account-from-image

## Context

Desktop now opens the add menu, which must close on the Escape key. Key handling does not belong in
the design system. The desktop root component context has no back dispatcher, so the back callbacks
of the components never fire on desktop.

## Decision

`desktopApp` gives the root component context a `BackDispatcher` and calls `back()` on Escape from a
key handler around `App`. The app entry point and the desktop E2E host use the same handler.

## Alternatives

- Escape in `FabMenu`: key handling in the design system.
- Escape only in the accounts UI while the menu is open: other screens keep no Escape.

## Consequences

- Escape also leaves the manual screen and closes sheets on desktop, like back on Android.
