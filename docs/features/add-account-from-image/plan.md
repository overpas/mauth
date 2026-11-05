# Add account from a QR image: plan

## Context

The user can add an account only by the camera scanner or by typing. A QR code that the user has as
a screenshot, a photo or a file cannot be used. This feature adds "Choose QR image" to the add menu
on Android, iOS and desktop: the system picker gives one image, mAuth reads the QR code and saves the
account at once, or shows a problem sheet on the accounts screen. Desktop gets the add menu for the
first time, and Escape acts as back on desktop.

## References

- Business spec: docs/features/add-account-from-image/business-spec.md
- Technical design: docs/features/add-account-from-image/tech-design.md
- Decisions: docs/decisions/0020-qr-image-module.md, docs/decisions/0021-otp-db-insert-if-new-secret.md,
  docs/decisions/0022-desktop-escape-as-back.md
- Design: https://claude.ai/artifact/T4KJBPXVJNECwezqTqSse4 (rows "Add account from a QR image" and
  "... desktop"), design system https://claude.ai/artifact/Bx3gUPnKJLnVycCLZtr5o2 (Flatbird)

## Approach

- New `:core:qr-image` (`kmp-compose-lib` + `kmp-di`): the UI launcher `rememberQrImagePicker(onResult:
  (PickedImage?) -> Unit): () -> Unit`, the `PickedImage` handle (a common interface, platform
  implementations internal), and the service `QrImageReader { suspend fun read(image: PickedImage):
  QrImageReadResult }` with `QrImageReadResult { Codes(texts: List<String>), NoCode, Unreadable }`,
  bound per platform in a `@BindingContainer @ContributesTo(AppScope::class)` container.
  - Android: `PickVisualMedia(ImageOnly)` launcher; reader opens the `Uri` through `ContentResolver`,
    decodes with `BitmapFactory` and `inSampleSize` (longest side ≤ 2048 px), and reads QR codes with
    ZXing `QRCodeMultiReader` (`TRY_HARDER`) on an `RGBLuminanceSource`.
  - iOS: `PHPickerViewController` (images, one item) presented from the view controller that hosts
    the Compose UI, delegate kept alive by the composable; image data through the item provider; reader
    uses Vision `VNDetectBarcodesRequest` (QR symbology) on the `CGImage` of `UIImage(data:)`, and
    `CIDetector` (QR type) when Vision fails or finds no code.
  - Desktop: FileKit (`io.github.vinceglb:filekit-dialogs-compose` 0.15.0, in `jvmMain` only)
    `rememberFilePickerLauncher(type = FileKitType.File(extensions = png, jpg, jpeg, webp), mode =
    Single)` for the native open-file dialog; `PickedImage` wraps its `PlatformFile`. The reader reads
    the bytes with FileKit `readBytes()`, decodes with `org.jetbrains.skia.Image.makeFromEncoded`
    into pixels and uses ZXing. 0.15.0 is the newest release built on Kotlin 2.4.10 and Compose
    1.11.1, the versions of the project; 0.16.0 and later need Compose 1.12 and Kotlin 2.4.20.
  - The ZXing pixel decoding is one internal class in an intermediate source set shared by
    `androidMain` and `jvmMain`; `libs.zxing.core` is added to it.
- `:core:db`: `OtpDb.insertIfNewSecret(info: OtpInfo): Boolean` inserts with one `INSERT ... SELECT ...
  WHERE NOT EXISTS` query, `false` when no row is inserted because the secret exists. The scan feature stays unchanged.
- `:feature:accounts`:
  - `add` store: `OnAddButtonClickHandler` always opens the menu; `State.isImportAvailable` becomes
    `isCameraAvailable` and hides "Scan QR code" and "Import from another app" on desktop. New
    intent `OnChooseImageClick` closes the menu and publishes `Label.RequestImage`.
  - New `image` store package: intents `OnImageRequest` (from the add label and from "Choose another
    image"), `OnImagePicked(image: PickedImage?)`, `OnProblemDismiss`, `OnChooseAnotherClick`;
    state `isPickerRequested`, `isReading`, `isReadingShown`, `problem: ImageProblem?`;
    `ImageProblem { NoCode, NotAnAccount, Duplicate(issuer, name), Unreadable }`; label
    `AccountAdded(accountId)`. Three actions with one handler each: read the image with
    `QrImageReader`; take the first text that `OtpAuthUriParser` reads as an account (else
    `NotAnAccount`, empty list → `NoCode`); save with `insertIfNewSecret` (`false` → `Duplicate`,
    any other database failure fails fast). `isReadingShown`
    turns on 300 ms after the reading starts, off when it ends. `OnChooseImageClick` is ignored
    while reading.
  - Component: owns the image store, maps its state into `AccountsState`, and on `AccountAdded`
    posts the existing `AccountsNotification.AccountAdded(id)` (scroll + mark + "Account added").
    A new component interface that `AccountsComponent` extends gets `onChooseImageClick`,
    `onImagePicked`, `onImageProblemDismiss` and `onChooseAnotherImageClick`, because detekt
    `ComplexInterface` limits `AccountsAddComponent`. The add button click is ignored while an image
    is read. Compose UI tests use the real component from `AccountsGraph`.
  - DI: `AccountsAppDependencies` gets `idGenerator` and `qrImageReader`; `AppGraphProviders`
    implements them.
  - UI: menu item "Choose QR image" (new `ic_image`) above "Scan QR code"; `rememberQrImagePicker`
    launched from a `LaunchedEffect(state.isImagePickerRequested)`; the reading pill and the four
    problem sheets in `ui/image/ImageUi.kt` (+ `ImageComponents.kt`).
- `:core:design`: `ic_image` glyph in the Flatbird stroke style; `FlatbirdToast` gets a leading
  icon choice so that one variant shows a turning ring (honours reduced motion); `FlatbirdSheet` gets
  an optional icon tone (warning, info) for the icon color.
- `desktopApp`: the root `DefaultComponentContext` gets a `BackDispatcher`; Escape calls `back()`
  through a key handler around `App` that both `main` and the e2e `DesktopApp` use. The add menu
  closes on back already (`BackCallback` in `DefaultAccountsComponent`).
- Strings in `core/strings` under the accounts group: `accounts_add_menu_image_label`,
  `accounts_image_reading_label`, and title/message/button strings per problem
  (`accounts_image_no_code_title`, …, `accounts_image_duplicate_title` with and without issuer,
  `accounts_image_cancel_label`, `accounts_image_done_label`, `accounts_image_choose_another_label`).

## Slices

1. DB insert-if-new. Test: `core/db/src/commonTest/.../SqliteOtpDbTest` (or its existing test) —
   `insertIfNewSecret` returns false and keeps one row for a known secret; true and inserts for a new
   one; fails to compile first. Code: `OtpDb.kt`, `SqliteOtpDb`, new `.sq` insert-if-new query, every
   `FakeOtpDb`. Check: `./gradlew :core:db:jvmTest`.
2. `:core:qr-image` reader. Test: `jvmTest` `JvmQrImageReaderTest` (fixture PNG and WebP of
   `otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP`, a blank image → `NoCode`, a text file →
   `Unreadable`, two codes → both texts) and `androidHostTest` decoder test over pixel arrays (as
   `QrFrameDecoderTest`). Code: module, `settings.gradle.kts`, per-platform readers and containers,
   iOS Vision reader. Check: `./gradlew :core:qr-image:jvmTest :core:qr-image:testAndroidHostTest`.
3. Picker launchers. Code: `rememberQrImagePicker` actuals (Android, iOS, desktop with FileKit);
   `filekit` version and `filekit-dialogs-compose` library in `gradle/libs.versions.toml`. No unit
   test (UI launcher, covered by E2E). Check: `./gradlew :core:qr-image:compileKotlinIosSimulatorArm64
   :core:qr-image:compileKotlinJvm`.
4. Add menu on all platforms. Test: `OnAddButtonClickHandlerTest` opens the menu when the camera is
   not supported; new `OnChooseImageClickHandlerTest`. Code: `add/` store and handlers, bindings.
   Check: `./gradlew :feature:accounts:jvmTest`.
5. Image store. Tests: one test class per handler under `feature/accounts/src/commonTest/.../image/
   handlers/` (picked null → nothing, first account code saved, not an account, no code,
   unreadable, duplicate with and without issuer, reading shown after 300 ms and not
   before, choose another re-requests the picker, dismiss clears the problem) and `ImageStoreTest`.
   Code: `image/` package, fakes `FakeQrImageReader`, `FakePickedImage`. Check: `./gradlew
   :feature:accounts:jvmTest`.
6. Component and UI. Tests: `DefaultAccountsComponent*Test` (image `AccountAdded` posts the
   notification and marks the row), `AccountsImageUiTest` in `uiTest` (menu item order on phones,
   desktop menu items, each sheet's title, "Choose another image" requests the picker, reading pill
   text), `FabMenu`/`FlatbirdToast`/`FlatbirdSheet` tests for the new parameters. Page object
   methods in `AccountsPage`, tags in `AccountsTags`. Check: `./gradlew :feature:accounts:jvmTest
   :core:design:jvmTest`.
7. Desktop Escape and menu. Tests: desktop e2e `AddAccountE2eTest` and the other desktop e2e tests
   get the "Click Enter manually" step; new `AddMenuE2eTest.addMenuClosesOnEscape`. Code:
   `desktopApp/src/main/.../RootComponentFactory.kt`, `main.kt`, e2e `DesktopApp.kt`. Check:
   `./gradlew :desktopApp:e2eTest`.
8. Phone E2E. Android `ChooseQrImageE2eTest.accountIsAddedFromPickedImage` (`GalleryImage` rule
   with an `otpauth` QR asset of issuer "QR Image Test", `PhotoPicker.pickNewestImage()`, the account
   in the list, no UI cleanup steps; `EmptyDatabaseRule` keeps a rerun safe); `androidApp` adds `:core:ui-test:gallery` to androidTest. iOS mirror
   `iosAppUITests/ChooseQrImageE2eTest.testAccountIsAddedFromPickedImage` with `GalleryImage.add` /
   `remove` and `PhotoPicker`; `UITestSupport` and the QR image are added to the `iosAppUITests`
   target; `Pages/AccountsPage.swift` mirrors the new page object methods. Check:
   `./scripts/android-e2e-test.sh`, then `./scripts/ios-e2e.sh`.
9. Docs. `testing.md`: desktop now opens the add menu; `architecture.md` tree lists
   `qr-image/`.

## Assumptions

- Library calls that throw for an anticipated case return `Result` through `runCatching`; no
  `try`/`catch` (user decision).
- A known secret is the only anticipated save outcome; other database failures fail fast, so there
  is no save error sheet (user decision).

- Assumed: the four problem sheets are bottom sheets on desktop too (user decision); the business
  spec drops "a centred dialog on desktop".
- Assumed: Escape is back app-wide on desktop (user decision).
- Assumed: iOS uses Vision first and `CIDetector` as the fallback when Vision fails or finds no
  code, because Vision gives no results on the simulator.
- Assumed: a picked image larger than 2048 px on its longest side is read in a smaller copy on all
  platforms: a lower sample size on Android, a thumbnail through ImageIO on iOS, and scaled pixels
  through Skia on desktop.
- Assumed: `ic_image` is drawn in the Flatbird stroke style, since the Flatbird icon set has no
  image glyph.
- Assumed: the Android and iOS pickers need no permission, so no new manifest or plist entry.
- Assumed: one Android and one iOS E2E test for the success path; the problem sheets are covered by
  handler and Compose UI tests.
- Assumed: no desktop E2E test picks a file, because the native dialog cannot be driven offscreen.

## Mandatory gates

- `integrity`: always.
- `detekt`, `unit`, `coverage`: code changes.
- `e2e-desktop`, `e2e-android`, `e2e-ios`: UI is added and changed (add menu, sheets, desktop menu).

## Protected-path exceptions

- `.claude/skills/code-conventions/references/testing.md` (desktop add button now opens a menu)
- `.claude/skills/code-conventions/references/architecture.md` (module tree)
- `docs/decisions/0020-qr-image-module.md` and `docs/features/add-account-from-image/tech-design.md`
  (the iOS CIDetector fallback, recorded by the user decision before the second run)
- `docs/decisions/0021-otp-db-insert-if-new-secret.md`, `docs/features/add-account-from-image/business-spec.md`
  and the tech design again (the review decisions on errors, the save query and the save error sheet)
- `.claude/skills/code-conventions/references/coding.md` (prefer result types to thrown exceptions)
- `config/detekt/*` (detekt rules 0.8.0 with `CatchWithoutResultType`)

## Demo

- ui: added
- Choose QR image to account added: Android test
  `by.overpas.mauth.e2e.ChooseQrImageE2eTest#accountIsAddedFromPickedImage`, iOS test
  `iosAppUITests/ChooseQrImageE2eTest/testAccountIsAddedFromPickedImage`.
- Changed flow, desktop add button: the desktop e2e `AddAccountE2eTest` on the base commit for the
  "before".

