# 0025. SecureContent composable for secret screens

- Status: accepted
- Date: 2026-11-15
- Feature: account-export

## Context

- The screen "Transfer codes" shows QR codes that hold secret keys. On Android it blocks
  screenshots and screen recording, and on all platforms the code hides in the app switcher.
  Source: user (criteria 14, 15).
- iOS and desktop cannot block a screenshot. Source: user (security section of the account export
  spec), external: iOS and desktop platforms.
- The project keeps no Activity reference in DI, so activity work happens in composables. Source:
  user (ADR 0016).
- Compose Multiplatform moves the lifecycle below "resumed" when Android shows the recent apps,
  when iOS resigns active and when the desktop window loses focus. Source: external: Compose
  Multiplatform lifecycle.

## Decision

The design system gets a secure content composable with a cover and a content. It shows the cover
while the lifecycle is below "resumed", else the content. While it is in composition, a platform
effect sets the Android secure window flag and clears it on dispose; on iOS and desktop the effect
does nothing.

## Invariants

- While the lifecycle is below "resumed", the secret content is not composed and the cover shows.
  When the lifecycle is "resumed" again, the content shows again. Why: the app switcher shows the
  screen of the app. Source: user (criterion 15). Enforced by: `SecureContentTest`
  "coverIsDisplayedWhenOnlyStarted", "contentIsNotComposedWhenOnlyStarted",
  "contentReturnsWhenResumedAgain".
- On Android the secure window flag is set exactly while the secret content is in composition.
  Why: without the flag a screenshot shows the code; a flag that stays blocks screenshots of other
  screens. Source: user (criterion 14), external: Android window flags. Enforced by: none.

## Left to code

The look of the cover and the shape of the platform effect.

## Alternatives

- A screen capture service in the platform module that the component calls on start and stop: it
  needs an Activity holder, and the flag can leak when a stop is missed.

## Consequences

- On desktop the code also hides while the window has no focus.
- A host UI test can check the cover, not the Android window flag. The flag needs a manual check.
