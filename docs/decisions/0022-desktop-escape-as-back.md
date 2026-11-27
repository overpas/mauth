# 0022. Escape is back on desktop

- Status: accepted
- Date: 2026-10-30
- Feature: add-account-from-image

## Context

- Desktop opens the add menu, which closes on the Escape key. Source: user (criterion 2).
- On desktop the Escape key acts as back on all screens. Source: user (criterion 2).
- The back callbacks of the components fire only through the back dispatcher of the root component
  context. Source: external: Decompose and Essenty.

## Decision

The desktop app shell gives the root component context a back dispatcher and calls back on Escape
from a key handler around the app content. The app entry point and the desktop E2E host use the
same handler.

## Invariants

- On desktop Escape is back on all screens: it closes the add menu, closes sheets and leaves the
  manual screen, also after a focused field is left. Why: the components close by their back
  callbacks, as with back on Android. Source: user (criterion 2). Enforced by: `AddMenuE2eTest`
  "addMenuClosesOnEscape", "addMenuClosesOnEscapeAfterAFocusedFieldIsLeft",
  "manualScreenClosesOnEscape".

## Left to code

How the key handler keeps the focus, its test tags and the key event phase that it uses.

## Alternatives

- Escape in the menu component of the design system: key handling in the design system.
- Escape only in the accounts UI while the menu is open: other screens keep no Escape.

## Consequences

- Escape also leaves the manual screen and closes sheets on desktop, like back on Android.
