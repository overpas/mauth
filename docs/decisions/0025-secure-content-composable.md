# 0025. SecureContent composable for secret screens

- Status: accepted
- Date: 2026-11-15
- Feature: account-export

## Context

The screen "Transfer codes" shows QR codes that hold secret keys. Android must block screenshots and
screen recording of it, and on all platforms the code must hide in the app switcher. The project has
no Android activity holder; activity work happens in composables. Compose Multiplatform moves the
lifecycle below `RESUMED` when Android shows the recent apps, when iOS resigns active and when the
desktop window loses focus.

## Decision

`:core:design` gets `SecureContent(cover, content)`. It shows `cover` while the lifecycle of
`LocalLifecycleOwner` is below `RESUMED`, else `content`. An `expect` composable effect sets the
window flag: the Android actual adds `FLAG_SECURE` to the window of `LocalActivity` while it is in
composition and clears it on dispose; the iOS and JVM actuals do nothing.

## Alternatives

- A `ScreenCapture` service in `:core:platform` that the component calls on start and stop: it
  needs an activity holder, and the flag can leak when a stop is missed.

## Consequences

- The flag lives exactly as long as the secret content is on screen.
- On desktop the code also hides while the window has no focus.
- A host UI test can check the cover, not the Android window flag.
