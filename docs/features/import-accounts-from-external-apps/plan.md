# Import accounts from Google Authenticator: plan

## Context

Users who move to mAuth must add each Google Authenticator account by hand. Google Authenticator
can export all accounts as one or more "transfer" QR codes (`otpauth-migration://offline?data=…`,
a Base64 protobuf). This feature scans those codes with the camera on Android and iOS, shows a
review list, and saves the ticked accounts at once. The business spec is confirmed by the user;
the design is in the mAuth design artifact.

## References

- Business spec: docs/features/import-accounts-from-external-apps/business-spec.md
- Technical design: docs/features/import-accounts-from-external-apps/tech-design.md
- Decisions: docs/decisions/0017-import-flow-as-one-root-destination.md,
  docs/decisions/0018-protobuf-for-google-transfer-codes.md,
  docs/decisions/0019-camera-access-store-in-core.md
- Design: https://claude.ai/artifact/T4KJBPXVJNECwezqTqSse4 (rows "Import from another app: Google
  Authenticator" and "Accounts list"), Flatbird DS https://claude.ai/artifact/Bx3gUPnKJLnVycCLZtr5o2

## Approach

- `:core:otp` gets `GoogleMigrationParser` (kotlinx-serialization-protobuf) that turns a transfer
  code text into a batch (batch id, index, size, accounts) or "not a transfer code". Each account
  is supported (name, issuer, `OtpConfig`) or unsupported (name, issuer).
- `:core:db` gets `OtpDb.insertAll(list)` that inserts in one SQLDelight transaction.
- The camera-access flow of the accounts screen (rationale sheet, system prompt, "camera access is
  off" sheet) moves to `:core:camera` as a reusable store plus the two sheets. Accounts and import
  both own an instance.
- New `:feature:add:importing` (+ `tags`, `ui-test`) is ONE root destination `Config.Import`. Inside,
  the component owns a non-saved Decompose child stack: Pick → GoogleSteps → TransferScanner →
  Review, and a child slot for the missing-code sheet. One session store (instance-kept, in memory
  only) holds the read batches and the ticks.
- Accounts: add menu item and empty-list button "Import from another app" (only when
  `CameraAccess.isSupported`), `AccountsNavigator.navigateToImport()`, and
  `AccountsComponent.onImported(count)` that posts the notification "N accounts imported" (detekt
  RedundantFunctionName rejects a name that repeats "Accounts" in `AccountsComponent`).
- Root: `RootImportNavigator` with `close()` (pop), `navigateToScan()` (replaceCurrent Scan),
  `navigateToAddManually()` (replaceCurrent AddManual), `onImported(count)` (pop, then call
  the accounts child, as `RootScanNavigator.onAccountAdded` does).

## Slices

Reuse: `OtpAuthUriParser` helpers in `core/otp/.../OtpAuthSecret.kt`, `OtpAuthAlgorithm.kt`,
`PercentDecoding.kt` (`plusAsSpace = false` for `data`); `QrCameraPreview` and
`rememberCameraAccessRequest` (`core/camera`); `ScannerViewfinder`, `Banner`, `FlatbirdSheet`,
`FlatbirdTopBar`, `BottomActionBar`, `ListGroup`, `Avatar`, `SelectableRow`, `EmptyState`,
`FlatbirdButton`, `FlatbirdToast` (`core/design/.../ui/`); `DispatchingHandlerExecutor`,
`SafeCoroutineExecutorScope`, `TestSafeCoroutineExecutorScope` (`core/arch`); the scan feature as
the template for module layout, DI (`ScanGraph`, `ScanBindings`, `*AppDependencies`,
`*RootDependencies`) and tests (`feature/add/scan`).

1. Transfer code parser. Test: `core/otp/src/commonTest/.../GoogleMigrationParserTest.kt` (fails:
   class missing) with literal transfer-code texts: a 2-account batch 1 of 2, HOTP with counter,
   8 digits, `Issuer:name` with no issuer, MD5 → unsupported, empty secret → unsupported, unknown
   type → unsupported, `otpauth://` text and bad Base64 → not a transfer code, `+` in data kept.
   Code: `GoogleMigrationParser.kt`, `GoogleMigrationResult.kt`, internal protobuf data classes;
   `libs.versions.toml` adds `kotlinx-serialization-protobuf` with `version.ref =
   "kotlinx-serialization-json"`; `core/otp/build.gradle.kts` adds the serialization plugin and the
   lib. Period always 30 s; digits 0/1 → 6, 2 → 8; algorithm 0/1 → SHA1, 2 → SHA256, 3 → SHA512.
   Check: `./gradlew :core:otp:jvmTest`.
2. Bulk insert. Test: the existing `SqliteOtpDb` test file in `core/db` gets `insertAll` cases
   (all rows stored; a failure stores none). Code: `OtpDb.insertAll`, `SqliteOtpDb` with
   `transaction {}`, every `FakeOtpDb` implements it. Check: `./gradlew :core:db:jvmTest`.
3. Camera-access store in core. Test: handler tests move from
   `feature/accounts/src/commonTest/.../add/handlers/` (OnScanClick, OnUseCameraClick,
   OnCameraAccessResult, OnCameraSheetDismiss, OnOpenSettingsClick) to `core/camera/src/commonTest`;
   accounts UI tests keep passing. Code: `core/camera/.../access/` store (State: sheet, access
   requested, pending request key; Labels: access granted with the key, navigate to manual entry),
   handlers, `CameraAccessBindings` binding container that feature graphs include,
   `CameraAccessSheets` composable (tags as parameters); strings renamed from `accounts_camera_*` to
   `camera_access_*` in a "Camera access" group; accounts add store keeps only the menu.
   Check: `./gradlew :core:camera:jvmTest :feature:accounts:jvmTest`.
4. Design additions. Code: `ic_download` glyph (download stroke icon of the design), a tick-box row
   component for the review list, a code-progress line (marks per code). Test: UI tests in
   `core/design/src/uiTest` for checked state and click. Check: `./gradlew :core:design:jvmTest`.
5. Import module and entry points. Test: `AccountsUiTest` (menu item and empty-list button call the
   component), `RootImportNavigatorTest`, `DefaultRootChildFactoryTest`, `ImportPick` UI test.
   Code: `settings.gradle.kts`, `shared/build.gradle.kts` (+ export/api of tags),
   `DefaultRootComponent` Child/Config `Import`, `AppGraphProviders`, `RootGraphProviders`,
   `nav/RootImportNavigator.kt`, `RootUi.kt`; `feature/add/importing` with `ImportComponent`,
   `ImportNavigator`, pick screen, camera-access instance (keys: QR scan, transfer scan);
   accounts menu item, empty button, notification `AccountsImported(count)`.
   Check: `./gradlew :feature:add:importing:jvmTest :shared:jvmTest :feature:accounts:jvmTest`.
6. Steps screen, transfer scanner and missing-code sheet. Test: session store handler tests (new
   code adds batch and notice; same index ignored; other batch id → notice, nothing kept; not a
   code → notice; last code → review; close with 0 / with missing codes); UI tests driving
   `onCodeRead(text)` on the component. Code: steps UI, scanner UI on `ScannerViewfinder` with
   `FlatbirdTheme(darkTheme = true)`, progress panel, missing sheet, `OnResume` closes the scanner
   when access is off. Check: `./gradlew :feature:add:importing:jvmTest`.
7. Review and import. Test: review handler tests (default ticks, tick/untick all, duplicates via
   `hasSecret` go to "already in mAuth", unsupported to "cannot be imported", duplicates inside
   one export shown once, import calls `insertAll` once and the navigator gets the count, failure
   shows the notice and keeps ticks); UI test for the disabled button and hint. Code: review UI,
   import handler with `IdGenerator`. Check: `./gradlew :feature:add:importing:jvmTest`.
8. E2E. Android `androidApp/src/androidTest/.../e2e/ImportGoogleAuthenticatorE2eTest.kt`:
   `accountsAreImportedAfterTransferCodeIsScanned` (`BackCameraImage("google-transfer.png")`: menu
   → import → Google → scan → review → import → list shows "Google Import A"; removes the accounts
   at the end) and `transferScannerShowsNoticeAfterItOpens` (default `back.png` → notice not
   empty). iOS `iosApp/iosAppUITests/ImportGoogleAuthenticatorE2eTest.swift`:
   `testTransferScannerShowsNoticeAfterItOpens` (allow camera → camera-error notice not empty), and
   Swift page objects `ImportPage.swift`. Image: 900x1200 PNG with the QR inside x 50–450,
   y 300–700, one batch 1 of 1 with 2 TOTP accounts with secrets not used by other images, made
   with ZXing core `QRCodeWriter` from the Gradle cache by a throwaway script in the scratchpad;
   only the PNG is committed. Check: `./scripts/android-e2e-test.sh`, then `./scripts/ios-e2e.sh`.

9. UI layout by destination (user decision after review round 1). The rule in
   `.claude/skills/code-conventions/references/architecture.md` ("Feature UI") now says: a feature
   with more than one destination (screen, sheet, dialog) puts each further destination in its own
   package `ui/<destination>/` with one `<Destination>Ui.kt` and an optional
   `<Destination>Components.kt`; `<Feature>Ui.kt` stays in `ui/` and switches between them.
   Code: move the import UI into `ui/` (ImportUi.kt, ImportComponents.kt) plus `ui/pick/`,
   `ui/steps/`, `ui/scanner/`, `ui/review/`, `ui/missing/`; in `:feature:accounts` put each sheet
   destination that `AccountsSheets.kt` draws in its own `ui/<destination>/` package and remove
   `AccountsSheets.kt`. Page objects, tags and test files keep their paths. Also: keep the
   name `AccountsComponent.onImported`; give the review its own `import_` string
   for the warning description instead of `scan_notice_warning_description`; when building the
   review fails (`PrepareReviewHandler`), show a notice in the scanner instead of a silent catch.
   Check: `./gradlew detekt :feature:add:importing:jvmTest :feature:accounts:jvmTest`.

## Assumptions

- Assumed: module path `:feature:add:importing`, package and namespace
  `by.overpas.mauth.feature.add.importing`, because `import` is a Kotlin and Java keyword and
  cannot be a package segment.
- Assumed: the inner child stack uses `serializer = null`; after process death the user sees
  "Import accounts" (the user chose "forget, start again").
- Assumed: "Scan QR code" on the pick screen goes through the import's camera-access instance, then
  replaces Import with the root Scan screen; "Enter manually" replaces Import with AddManual.
- Assumed: the "Account added"-style toast for imports shows no marked row and no scroll.
- Assumed: duplicate check for the review uses `OtpDb.hasSecret` per account when the review opens.
- Assumed: `insertAll` is all-or-nothing in one transaction; no schema change, no migration.
- Assumed: "Stop scanning" shows only after the first code is read, as in the design.
- Assumed: new strings use the prefix `import_` in an "Import" group after "Scan".
- Assumed: the camera-access store's request key is a feature-owned value echoed in the granted
  label, so one instance serves two scan buttons.

## Mandatory gates

`integrity`, `detekt`, `unit`, `coverage` (production code changes), `e2e-android`, `e2e-ios`
(UI added and changed).

## Protected-path exceptions

Slice 3 moves the camera-access handler tests from `:feature:accounts` to `:core:camera`, so these
old test paths may be deleted or renamed:

- feature/accounts/src/commonTest/kotlin/by/overpas/mauth/feature/accounts/add/handlers/OnOpenSettingsClickHandlerTest.kt
- feature/accounts/src/commonTest/kotlin/by/overpas/mauth/feature/accounts/add/handlers/OnUseCameraClickHandlerTest.kt
- feature/accounts/src/commonTest/kotlin/by/overpas/mauth/feature/accounts/add/handlers/OnCameraAccessResultHandlerTest.kt
- feature/accounts/src/commonTest/kotlin/by/overpas/mauth/feature/accounts/add/handlers/OnCameraSheetDismissHandlerTest.kt

The user approved the UI layout rule change of slice 9 in:

- .claude/skills/code-conventions/references/architecture.md

## Demo

- ui: added
- Import from Google Authenticator: Android test
  `by.overpas.mauth.e2e.ImportGoogleAuthenticatorE2eTest#accountsAreImportedAfterTransferCodeIsScanned`,
  iOS test `iosAppUITests/ImportGoogleAuthenticatorE2eTest/testTransferScannerShowsNoticeAfterItOpens`.
- Changed flow (add menu has a third item): before recording with
  `by.overpas.mauth.e2e.ScanQrCodeE2eTest#accountIsAddedAfterQrCodeIsScanned` and
  `iosAppUITests/ScanQrCodeE2eTest/testManualScreenOpensFromTheScanner`.

## Verification

Each slice runs its focused check. The feature-build workflow then runs the gates with
`scripts/feature-factory/gates.py` (detekt, `allTests`, `koverVerify`, Android E2E on the script's
emulator with the camera relay, then iOS E2E after the emulator stops).
