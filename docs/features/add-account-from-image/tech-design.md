# Add account from a QR image: technical design

## Context

The add menu exists only on phones. Desktop opens the manual screen directly, because
`CameraAccess.isSupported` is false there and `OnAddButtonClickHandler` publishes the manual label.
The parse, the duplicate check and the save live only in the scan feature (`SaveAccountHandler`). No
image picker and no still-image QR reader exist. ZXing is only in `androidMain` of `:core:camera`,
and the JDK ImageIO cannot read WebP. The accounts screen already shows "Account added" and marks the
row from `AccountsNotification.AccountAdded(id)`. Gallery test tools exist for Android
(`:core:ui-test:gallery`) and iOS (`iosApp/UITestSupport/`), with no callers yet.

## Design

- Modules: new `:core:qr-image` (`kmp-compose-lib`, `kmp-di`). No new feature module and no new root
  destination: the picker, the reading message and the sheets belong to the accounts screen.
- `:core:qr-image`:
  - `rememberQrImagePicker(onResult: (PickedImage?) -> Unit): () -> Unit`, a composable UI launcher
    with one actual per platform.
  - `PickedImage`, a common interface with internal platform implementations.
  - `QrImageReader { suspend fun read(image: PickedImage): QrImageReadResult }` and
    `QrImageReadResult { Codes(texts), NoCode, Unreadable }`, bound per platform in a
    `@BindingContainer @ContributesTo(AppScope::class)` container.
  - Android: `PickVisualMedia(ImageOnly)`; the reader opens the `Uri` through `ContentResolver`,
    decodes with `BitmapFactory` and `inSampleSize` (longest side up to 2048 px), and reads the codes
    with ZXing `QRCodeMultiReader` and `TRY_HARDER` on an `RGBLuminanceSource`.
  - iOS: `PHPickerViewController` (images, one item), presented from the view controller that
    hosts the Compose UI, with a delegate that the composable keeps alive; the reader uses Vision
    `VNDetectBarcodesRequest` with the QR symbology on a `CGImage` thumbnail from ImageIO with the
    longest side up to 2048 px, and
    `CIDetector` with the QR type when Vision fails or finds no code.
  - Desktop: FileKit `filekit-dialogs-compose` 0.15.0 in `jvmMain` only,
    `rememberFilePickerLauncher` for one file with the extensions png, jpg, jpeg and webp; the reader
    reads the bytes, decodes them with `org.jetbrains.skia.Image.makeFromEncoded`, scales the pixels
    to a longest side of up to 2048 px and uses ZXing.
  - The ZXing pixel decoding is one internal class in a source set that `androidMain` and `jvmMain`
    share.
- Data: `OtpDb.insertIfNewSecret(info: OtpInfo): Boolean` in `:core:db`, one `INSERT ... SELECT ...
  WHERE NOT EXISTS` statement; no inserted row means the secret is already stored. No schema change
  and no migration.
- State, `:feature:accounts`:
  - `add` store: the add button always opens the menu. `isImportAvailable` becomes
    `isCameraAvailable` and hides "Scan QR code" and "Import from another app" on desktop.
    `OnChooseImageClick` closes the menu and publishes `RequestImage`.
  - New `image` store: intents for the image request, the picked image (or none), "Choose another
    image" and the sheet dismiss. State: the picker request flag, reading, the reading message shown
    after 300 ms, and the problem (`NoCode`, `NotAnAccount`, `Duplicate(issuer, name)`,
    `Unreadable`). Label `AccountAdded(accountId)`. The first text that
    `OtpAuthUriParser` reads as an account is saved; no account text gives `NotAnAccount`, no text
    gives `NoCode`. Reading the image, finding the account code and saving it are three actions
    with one handler each.
  - The component owns the image store, maps its state into `AccountsState` and posts
    `AccountsNotification.AccountAdded(id)` on the label.
- UI: "Choose QR image" with a new `ic_image` above "Scan QR code"; the picker launches from a
  `LaunchedEffect` on the request flag, as the camera access prompt does; the reading message and
  the four sheets in `ui/image/`. The sheets are bottom sheets on all platforms.
- Design system: `ic_image` in the Flatbird stroke style; `FlatbirdToast` gets a leading icon choice
  with a turning ring variant that honours reduced motion; `FlatbirdSheet` gets an optional icon tone
  for the warning and info icons.
- DI: `AccountsAppDependencies` gets `idGenerator` and `qrImageReader`, implemented by the app shell.
  No new AppScope graph.
- Desktop: the root component context gets a `BackDispatcher`; Escape calls `back()` from a key
  handler around `App`, used by the app entry point and the E2E host.
- Tests: handler tests per intent, `jvmTest` reader tests with PNG and WebP fixtures, an
  `androidHostTest` decoder test over pixel arrays, Compose UI tests through the component
  callbacks, one Android and one iOS E2E test that picks a QR image from the gallery, and a desktop
  E2E test for Escape. The desktop E2E tests that add an account get the "Enter manually" step.
- Errors: a library call that throws for an anticipated case (no code found, bad image data, a
  file that cannot be read) returns a `Result` through `runCatching`. A known secret is the only
  anticipated save outcome; any other database failure fails fast.
- Security: the image and the file path stay in memory only; the QR text and the secret never go to
  logs, messages or the state keeper.

## Decisions

- [0020. QR image reading in a core module, FileKit on desktop](../../decisions/0020-qr-image-module.md)
- [0021. Insert-if-new-secret in OtpDb](../../decisions/0021-otp-db-insert-if-new-secret.md)
- [0022. Escape is back on desktop](../../decisions/0022-desktop-escape-as-back.md)

## Risks

- The iOS picker delegate must stay alive while the picker is open.
- Vision finds no code in a picked image on the iOS simulator, so the E2E test there goes through
  the `CIDetector` fallback.
- The Photo Picker UI on the E2E emulator can change with Google Play updates; `PhotoPicker` finds
  the photo by "Photo taken on".
- Skia is a transitive Compose Desktop API, so a Compose update can move it.
- FileKit stays on 0.15.0 until the project moves to Compose 1.12 and Kotlin 2.4.20.
- The `:core:qr-image` actuals count against the 80 % coverage bound.
