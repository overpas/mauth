# Add account by QR code scan: plan

## Context

Users must type a Base32 secret to add an account. Sites show a QR code (`otpauth://` URI) for
this. The feature adds an add menu (Scan QR code / Enter manually) on Android and iOS, a camera
permission flow, a scanner screen, and a save-at-once with "Account added" on the list. Desktop
keeps the add button going straight to the manual screen. Nothing exists yet: no camera, no
permission handling, no `otpauth` parser, no duplicate check.

## References

- Business spec: docs/features/qr-code-account-scanning/business-spec.md
- Technical design: docs/features/qr-code-account-scanning/tech-design.md
- Decisions: docs/decisions/0014-qr-camera-module.md, docs/decisions/0015-scanner-as-accounts-child.md,
  docs/decisions/0016-camera-access-service-and-ui-launcher.md
- Design: https://claude.ai/artifact/T4KJBPXVJNECwezqTqSse4 ("Add account by QR code" row),
  https://claude.ai/artifact/Bx3gUPnKJLnVycCLZtr5o2 (Flatbird); offline copies in
  docs/features/qr-code-account-scanning/flatbird/

## Approach

- `:core:otp` gets a pure `otpauth://` parser; `:core:db` gets a lookup by secret.
- `:core:platform` gets a `CameraAccess` service (supported, status, mark asked, open settings).
- New `:core:camera` (Compose) holds the platform camera: a `QrCameraPreview` composable
  (Android CameraX + ZXing core, iOS AVFoundation via Kotlin/Native `UIKitView`, desktop none)
  and a `rememberCameraAccessRequest` launcher.
- `:core:design` gets the Flatbird FabMenu, a general Sheet, a Banner with tones, the
  ScannerViewfinder overlay and the camera, qr-code and torch icons.
- New `:feature:add:scan` (+ `tags`, `ui-test`) holds the scanner component, store and UI.
- `:feature:accounts` gets an add store (menu, sheets, permission), opens the scanner as a root
  destination, and marks and announces the added account. No feature depends on another feature.

## Slices

1. Parser. Test: `core/otp/src/commonTest/.../OtpAuthUriParserTest.kt` fails (no parser). Code:
   `core/otp/.../OtpAuthUriParser.kt` returning a sealed result (account fields without id, or not
   an account) per AC 17 and 18 and the edge cases (issuer value wins, URL-decode, trim, lowercase,
   spaces and `=` in the secret, defaults, ranges, no name and no issuer). Check:
   `./gradlew :core:otp:jvmTest`.
2. Duplicate lookup. Test: core:db test for `hasSecret` fails. Code: `OtpEntries.sq` query
   `countOtpEntriesBySecret` (no schema change), `OtpDb.hasSecret(secret: Secret): Boolean`, all
   `FakeOtpDb`s. Check: `./gradlew :core:db:jvmTest`.
3. Camera access service. Test: per-platform tests like `AndroidSecureClipboardTest` (Robolectric
   grant/deny, asked flag) and jvm (`isSupported == false`). Code: `core:platform`
   `CameraAccess { isSupported; status(): CameraAccessStatus (NotAsked, Granted, Denied);
   markAsked(); openSettings() }`; Android (checkSelfPermission + a persisted "asked" flag + the
   app details settings intent), iOS (`AVCaptureDevice.authorizationStatusForMediaType`,
   `UIApplicationOpenSettingsURLString`), jvm (unsupported). Bound in the `*ServiceProviders`
   containers. `AndroidManifest.xml`: CAMERA permission + `uses-feature camera required=false`;
   `Info.plist`: `NSCameraUsageDescription`. Check: `./gradlew :core:platform:allTests`.
4. Design system. Test: `core/design` UI tests for FabMenu (open, items, close), Sheet, Banner
   tones, ScannerViewfinder slots. Code: `FabMenu`, `FlatbirdSheet` (ConfirmationSheet reuses it),
   `Banner(tone)`, `ScannerViewfinder` (scrim, 248 window, corner marks, hint, banner slot),
   `ic_camera`, `ic_qr_code`, `ic_torch` from the Flatbird assets, dimens. Check:
   `./gradlew :core:design:jvmTest`.
5. Camera module. Code: new `:core:camera` (`kmp-compose-lib`): `expect QrCameraPreview(isTorchOn,
   onCodeRead, onTorchAvailabilityChange, onCameraError, modifier)` and `expect
   rememberCameraAccessRequest(onResult): () -> Unit`; Android CameraX `PreviewView` in
   `AndroidView` + `ImageAnalysis` with ZXing `QRCodeReader`; iOS `UIKitView` with
   `AVCaptureSession`, `AVCaptureMetadataOutput` (QR only), `AVCaptureVideoPreviewLayer`, torch via
   `lockForConfiguration`, `requestAccessForMediaType`; jvm calls `onCameraError` and
   `onResult(false)`. Keep actuals thin. Check: `./gradlew :core:camera:allTests`.
6. Scanner feature. Test: `feature/add/scan/src/commonTest` handler tests (good code saves and
   publishes `AccountAdded(id)`, not-account message, duplicate message with/without issuer, same
   text read twice ignored, save failure message, torch toggle and availability, camera error,
   access lost on resume closes) and `src/uiTest/ScanUiTest` (title, hint, banners, torch hidden,
   Enter manually, close). Code: `ScanComponent`, `ScanState`, `ScanNavigator { onAccountAdded(id);
   navigateToAddManually(); close() }`, `scan/ScanStore` + handlers, `di/`, `ui/ScanUi.kt` (always
   `FlatbirdTheme(darkTheme = true)`), `tags/ScanTags`, `ui-test/ScanPage`, strings `scan_*`.
   Check: `./gradlew :feature:add:scan:jvmTest`.
7. Accounts: add menu and permission. Test: handler tests for the new `add/` store (unsupported →
   NavigateToAddManually; supported → menu; Scan with Granted / NotAsked / Denied; Use the camera →
   RequestCameraPermission + markAsked; result granted/denied; Open settings) and
   `AccountsUiTest` cases (menu items, close, rationale and denied sheet texts and buttons). Code:
   `feature/accounts/.../add/` store, `AccountsState` fields, `AccountsUi` uses `FabMenu`, the two
   sheets and the permission launcher. Check: `./gradlew :feature:accounts:jvmTest`.
8. Accounts: scanner destination and added account. Test: root navigator tests that the scanner
   closes, replaces itself with the manual screen, and gives the added account id to the accounts
   screen, also after a restored stack; component test that the given id posts the notification and
   marks the account until the notification expires; UI test that the marked row is selected and
   "Account added" shows. Code: a root scanner destination and its navigator, an accounts navigator
   method that opens it, an accounts component input for the added account id, the mark derived
   from the notification, scroll to the marked row with `BringIntoViewRequester` once it is in the
   list. Check: `./gradlew :feature:accounts:jvmTest :shared:jvmTest`.
9. App wiring. Code: the app shell implements the app and root dependencies of the accounts and
   scan features, `settings.gradle.kts`, `shared` `api` + `export` of
   `:feature:add:scan:tags`, `androidApp` androidTest deps on the scan `ui-test`, root uiTest fakes.
   Check: `./gradlew :shared:jvmTest` and `allTests`.
10. E2E. Code: `AccountsPage` (Kotlin and Swift) gets menu methods; existing E2E tests that add an
    account go through "Enter manually"; new `ScanQrCodeE2eTest` on both platforms and
    `ScanPage.swift`. The Android test has 3 tests on the emulator camera QR image
    (`QR Scan Test`, `scan@example.com`, secret `GEZDGNBVGY3TQOJQ`). Each test removes that account
    at the end with search, long click, Remove and confirm, so the next test in the same run starts
    without it:
    `accountIsAddedAfterQrCodeIsScanned` (scan, the scanner closes, search finds the account; the
    toast and the mark last 2 s, so a slow emulator can miss them, and UI tests cover them); `alreadyAddedNoticeIsDisplayedWhenAddedAccountIsScanned` (add the same account
    with "Enter manually", scan, the notice is not empty, close the scanner, the accounts screen
    shows); `manualScreenOpensFromScannerAfterAlreadyAddedNotice` (the same manual add, scan, the
    notice, "Enter manually" opens the manual screen, system back returns to the accounts screen).
    Page objects get only the methods these tests need, such as
    `ScanPage.assertRootContainerDoesNotExistAfterCodeRead()` (waits for the camera read).
    The iOS tests do not change: the simulator has no camera. Check: `./scripts/android-e2e-test.sh`,
    then `./scripts/ios-e2e.sh`.

## Assumptions

- Assumed: `CameraAccess.isSupported` (false on desktop) decides menu vs direct manual add, as
  `SecureClipboard.hasSystemConfirmation` does; `currentPlatform` stays unused.
- Assumed: Android "not asked" vs "denied" uses a persisted "asked" flag set on "Use the camera",
  because Android has no API for "never asked" without an Activity.
- Assumed: the duplicate check is a new SQL query on the secret BLOB, no schema change or migration.
- Assumed: `OtpAuthUriParser` lives in `:core:otp` next to `Secret` and Base32.
- Assumed: UI tests drive camera events through component callbacks (`onCodeRead`, `onCameraError`),
  not through a fake preview.
- Assumed: the "Account added" mark uses `SelectableRow` selected (ember soft) and ends with the
  notification (2 s, the existing lifetime).
- Assumed: reading pauses while a save runs, so one code saves once.
- Assumed: on resume the scanner re-checks `CameraAccess.status()` and closes when not Granted.
- Assumed: latest stable CameraX and ZXing core releases at least two weeks old; Android E2E denial
  is not tested (revoking the instrumented package's permission kills the test process), only the
  granted path via `GrantPermissionRule`.
- Assumed: iOS E2E resets the camera authorization with `XCUIApplication.resetAuthorizationStatus`
  and answers the system alert through springboard; the simulator shows the camera-can't-start
  banner because it has no camera.

## Mandatory gates

`integrity`, `detekt`, `unit`, `coverage`, `e2e-android`, `e2e-ios`. Code and UI are added, so all
gates are mandatory. Coverage: no exclusion; keep camera actuals thin (user decision).

## Protected-path exceptions

- `docs/features/qr-code-account-scanning/business-spec.md` and `tech-design.md`: the user asked for
  the full-screen menu scrim and for a real camera scan in the Android E2E test.
- `docs/decisions/0014-qr-camera-module.md` and `docs/decisions/0016-camera-access-service-and-ui-launcher.md`:
  the same requests change the camera and E2E decisions.

## Demo

- ui: added
- Scan to save (Android): Android test `by.overpas.mauth.e2e.ScanQrCodeE2eTest#accountIsAddedAfterQrCodeIsScanned`.
- Already added notice (Android): Android test `by.overpas.mauth.e2e.ScanQrCodeE2eTest#alreadyAddedNoticeIsDisplayedWhenAddedAccountIsScanned`.
- Manual screen from the scanner (Android): Android test `by.overpas.mauth.e2e.ScanQrCodeE2eTest#manualScreenOpensFromScannerAfterAlreadyAddedNotice`.
- Camera access (iOS): iOS tests `iosAppUITests/ScanQrCodeE2eTest/testScannerShowsCameraErrorWhenCameraIsAllowed`,
  `iosAppUITests/ScanQrCodeE2eTest/testCameraOffSheetIsDisplayedWhenCameraIsDenied`
  and `iosAppUITests/ScanQrCodeE2eTest/testManualScreenOpensFromTheScanner`.
- Changed flow, manual add through the menu: `by.overpas.mauth.e2e.AddAccountE2eTest` and
  `iosAppUITests/AddAccountE2eTest` on the base commit for the "before" recording.

