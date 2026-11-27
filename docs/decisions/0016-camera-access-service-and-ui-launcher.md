# 0016. Camera access as a service, the prompt as a UI launcher

- Status: accepted
- Date: 2026-10-17
- Feature: qr-code-account-scanning

## Context

- A rationale sheet shows before the first system prompt and a "camera access is off" sheet after
  a denial, so the store must know if the app has not asked yet, has access or was denied. Source:
  user (criteria 3, 6, 7).
- On Android the system prompt needs an Activity, and no API tells "never asked" without an
  Activity. Source: external: Android runtime permissions.
- The iOS simulator has no camera. Source: external: iOS simulator.
- The Android emulator can show an image file as its back camera. Source: external: Android
  emulator.

## Decision

A platform service tells the camera access status, marks the camera as asked and opens the system
settings, with Android, iOS and desktop implementations. The system prompt is a composable
launcher in the camera module: the store publishes a label, the UI launches the prompt, and the UI
gives the result back to the store as an intent. E2E tests cover only the real paths: the Android
E2E script boots its own emulator, whose back camera shows a QR image of a test account.

## Invariants

- The status has three values: never asked, granted and denied. A granted permission is granted,
  also after an earlier ask. Why: each value leads to a different sheet or to the scanner. Source:
  user (criteria 3, 6, 7). Enforced by: `AndroidCameraAccessTest`
  "statusIsNotAskedBeforeTheUserIsAsked", "statusIsDeniedAfterTheUserIsAskedAndDenies",
  "statusIsGrantedEvenWhenAskedBefore".
- On Android the "asked" fact is persisted in the app storage. A tap on "Use the camera" sets it
  before the prompt shows. Why: Android cannot tell "never asked" from "denied" without it, so
  each later tap after a denial shows the "camera access is off" sheet. Source: user (criterion 7),
  external: Android runtime permissions. Enforced by: `AndroidCameraAccessTest`
  "askedFlagIsKeptByAnotherInstance", `OnUseCameraClickHandlerTest` "camera is marked as asked".
- The permission is asked only after a tap on "Scan QR code" and the rationale. Source: user (spec
  Security and privacy). Enforced by: `OnScanClickHandlerTest` "rationale shows when the camera was
  never asked", "access is not granted when the camera was never asked".
- Only the UI launches the system prompt, and its result goes back to the store. Why: the
  dependency graph holds no Activity reference. Source: user (ADR 0016). Enforced by:
  `DefaultCameraAccessComponentTest` "use camera click requests the access", "denied result shows
  the camera off step".
- "Open settings" opens the system settings page of mAuth. Source: user (criterion 8).
  Enforced by: `AndroidCameraAccessTest` "settingsOpenTheAppDetailsAction",
  "settingsOpenThePageOfThisApp".
- Desktop camera access is not supported. Source: user (criterion 19). Enforced by:
  `JvmCameraAccessTest` "camera access is not supported".
- The apps have no fake camera and no test seam. Source: user (ADR 0016). Enforced by: none.

## Left to code

The names and the shape of the service, the storage key of the "asked" fact, the launcher API, the
platform settings call, and how the E2E script and the tests set the camera image.

## Alternatives

- The service also shows the prompt, with a current-Activity holder that the main Activity sets:
  all logic in the store, but an Activity reference in DI.
- A debug-only fake scanner selected by a launch flag: E2E and the demo could show a live scan,
  but both app entries get a test seam.
- A build task that sets the camera image of every running AVD before the connected tests: no own
  AVD, but it changes the user's AVDs and needs one emulator restart.
- Gradle managed devices: Gradle owns the device, but they have no camera setting.

## Consequences

- Store handlers test the whole flow with a fake service.
- On Android, "Clear storage" resets the "asked" fact, and the rationale shows again before the
  system prompt.
- The Android E2E tests cover scan to save, the duplicate notice and the manual screen from the
  scanner, on the emulator of the E2E script. A run on another device shows no test image.
- No E2E test covers the Android denial or a live scan on iOS; the Compose UI tests cover them.
