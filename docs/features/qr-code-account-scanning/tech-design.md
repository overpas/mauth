# Add account by QR code scan: technical design

## Context

The accounts screen has a single-action floating button that opens the root AddManual screen. No
camera, camera permission, `otpauth://` parser or lookup by secret exists. Platform services are
interfaces in `:core:platform` with one implementation per platform, bound in the
`*ServiceProviders` containers (ADR 0012). The accounts list is a `verticalScroll` column, not a
lazy list. The Android app has no Activity reference in DI. The iOS simulator has no camera, and
the E2E builds have no test seam. The Android emulator camera can show an image file.

## Design

- Modules: new `:core:camera` (`kmp-compose-lib`) with CameraX and ZXing core in `androidMain`
  and AVFoundation through Kotlin/Native in `iosMain`; new `:feature:add:scan` with its `tags` and
  `ui-test` modules. No feature depends on another feature.
- Data: `:core:otp` gets `OtpAuthUriParser`, a pure parser with a sealed result (the account
  fields without an id, or not an account). `:core:db` gets the query `countOtpEntriesBySecret`
  and `OtpDb.hasSecret(secret)`. No schema change and no migration.
- Platform: `:core:platform` gets `CameraAccess` with `isSupported`, `status()` (not asked,
  granted, denied), `markAsked()` and `openSettings()`. Android reads the permission and a
  persisted "asked" flag and opens the app details settings; iOS reads the AVFoundation
  authorization status and opens the app settings URL; desktop is not supported. The Android
  manifest declares the camera permission and an optional camera feature; the iOS plist has the
  camera usage text.
- Camera: `:core:camera` has the common composables `QrCameraPreview` (torch on, code read, torch
  available, camera error) and `rememberCameraAccessRequest` (shows the system prompt and
  reports the result). The platform code stays thin: Android uses `PreviewView` in `AndroidView`
  and `ImageAnalysis` with the ZXing QR reader; iOS uses `UIKitView` with `AVCaptureSession`,
  `AVCaptureMetadataOutput` for QR only and `AVCaptureVideoPreviewLayer`; desktop reports a
  camera error and a denied prompt.
- Design system: `:core:design` gets `FabMenu`, a general `FlatbirdSheet` (which
  `ConfirmationSheet` reuses), `Banner` with tones, `ScannerViewfinder` (scrim, 248 px window,
  corner marks, hint, banner slot), and the camera, qr-code and torch icons from the Flatbird
  assets. The scanner UI always uses `FlatbirdTheme(darkTheme = true)`.
- State: the accounts `add` store holds the open menu and the sheet (none, rationale, denied) and
  publishes the labels to request the permission, open the scanner and open the manual screen.
  The scan store holds the banner (none, not an account, duplicate with issuer and name, camera
  error, save failed), the torch state, the torch availability, the last read text and a saving
  flag. The marked account id comes from the "Account added" notification and ends with it.
- Navigation: the scanner is a root destination, equal to the accounts and manual screens. The
  accounts screen opens it through its navigator when the camera access is on. The root implements
  the scanner navigator: close and back pop the scanner, "Enter manually" replaces it with the
  manual screen, and a saved account pops it and then gives the account id to the accounts screen.
  The root config is serializable, so an open scanner comes back after process death.
- DI: each feature graph takes its own app and root dependencies, which the app shell implements.
  `CameraAccess` reaches the accounts and scan stores through their app dependencies. No new
  AppScope graph.
- Tests: handler and parser tests in `commonTest`; Compose UI tests drive camera events through
  the scan component callbacks. E2E covers the real paths only (ADR 0016). On Android the E2E script
  boots its own emulator, whose back camera shows a QR image of a test account. The
  E2E tests scan it: one saves the account, one shows the "already in mAuth" notice and closes the
  scanner, one opens the manual screen from the scanner. Each test removes the account at the end.
  The camera read timeout is 15 s. On the 1-core emulator, the camera binds in under 0.5 s after the
  tap on "Scan QR code", ZXing needs about 1 s for each 640x480 frame, and the result shows 2.5 s to
  4 s after the tap, so 15 s keeps headroom for a slow emulator. The scan test waits for the
  scanner to close, not for the 2 s toast: on a loaded 1-core, 2 GB emulator one idle wait takes
  longer than the toast lives. Run the E2E tests on an emulator with 4 cores and 4 GB RAM.
  On the iOS simulator E2E covers the prompt, the denied sheet, the camera error and the manual
  screen.
- Security: camera frames stay in memory. The QR text and the secret never go to logs, messages
  or the state keeper.

## Decisions

- [0014. QR camera in a core module](../../decisions/0014-qr-camera-module.md)
- [0015. Scanner as a child of the accounts screen](../../decisions/0015-scanner-as-accounts-child.md) (superseded)
- [0016. Camera access as a service, the prompt as a UI launcher](../../decisions/0016-camera-access-service-and-ui-launcher.md)

## Risks

- The Kotlin/Native AVFoundation delegate needs an `NSObject` subclass that the composable keeps
  alive for the session.
- The camera actuals count against the 80 % coverage bound; the user chose no exclusion.
- The add button opens a menu on Android and iOS, so the E2E tests and page objects that add an
  account change.
- The emulator shows only a part of the camera image. The QR code must stay inside that part, else
  the Android scan E2E tests fail.
- No iOS E2E test covers a live scan; the Compose UI tests cover scan to save there.
