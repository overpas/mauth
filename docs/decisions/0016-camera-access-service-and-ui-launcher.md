# 0016. Camera access as a service, the prompt as a UI launcher

- Status: accepted
- Date: 2026-10-17
- Feature: qr-code-account-scanning

## Context

The feature shows a rationale sheet before the first system prompt and a "camera access is off"
sheet after a denial, so the store must know if the app has not asked yet, has access, or was
denied. On Android the system prompt needs an Activity, and DI has only the application context.
Android has no API that tells "never asked" without an Activity. The iOS simulator has no camera,
and the E2E builds have no test seam.

## Decision

`:core:platform` holds a `CameraAccess` service with `isSupported`, `status()`, `markAsked()` and
`openSettings()`, with Android, iOS and desktop implementations. Android keeps a persisted "asked"
flag that `markAsked()` sets when the user taps "Use the camera". The system prompt is a
composable launcher, `rememberCameraAccessRequest` in `:core:camera`: the store publishes a
label, the UI launches the prompt, and the UI gives the result back to the store as an intent.
E2E tests cover only the real paths, with no fake camera in the apps. On Android a build task
sets the emulator back camera to a QR image of a test account before the connected tests, so the
E2E tests scan a real camera picture.

## Alternatives

- The service also shows the prompt, with a current-Activity holder that `MainActivity` sets:
  all logic in the store, but an Activity reference in DI.
- A debug-only fake scanner selected by a launch flag: E2E and the demo could show a live scan,
  but both app entries get a test seam.

## Consequences

- Store handlers test the whole flow with a fake `CameraAccess`.
- On Android, "Clear storage" resets the "asked" flag, and the rationale shows again before the
  system prompt.
- The Android E2E tests cover scan to save, the duplicate notice and the manual screen from the
  scanner, on any emulator, with no launch flag. The build task changes the camera settings of the
  AVD, and they stay after the tests. An AVD that never had the camera image needs one emulator
  restart, because the emulator reads these settings at start.
- No E2E test covers the Android denial or a live scan on iOS; the Compose UI tests cover them.
