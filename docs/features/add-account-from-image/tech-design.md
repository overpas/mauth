# Add account from a QR image: technical design

## Constraints and invariants

The criteria numbers refer to the business spec.

### Add menu and picker

- The add menu shows the items of criterion 1 on phones and of criterion 2 on desktop.
  Why (inferred): scan and import need a camera, and desktop has none. Source: user (criteria 1, 2,
  scope). Enforced by: `AccountsImageUiTest` "menuItemsAreOrderedFromTopToBottomOnPhones",
  "desktopMenuHasTheManualAndTheImageItems", "desktopMenuHasNoScanItem",
  "desktopMenuHasNoImportItem".
- "Choose QR image" closes the menu and asks for the system picker of the platform, for one image.
  Source: user (criterion 3). Enforced by: `OnChooseImageClickHandlerTest` "menu closes", "image is
  requested", `DefaultAccountsImageComponentTest` "choose image click requests the picker".
- No permission prompt and no sheet shows before the picker. Why: the system pickers give mAuth
  only the chosen image, so a permission asks for more access than the feature needs. Source: user
  (criterion 3, security section of the spec), external: Android Photo Picker, iOS PHPicker.
  Enforced by: none.
- While an image is read, a tap on "Choose QR image" does nothing: the add menu does not open and
  no picker opens. Why (inferred): a second reading can report a result for the wrong image.
  Source: user (spec edge cases). Enforced by: `OnAddButtonClickHandlerTest` "menu stays closed
  while an image is being read", `OnImageRequestHandlerTest` "picker is not requested while an
  image is read".
- A picker that closes with no image shows no message and no sheet. Source: user (criterion 4).
  Enforced by: `OnImagePickedHandlerTest` "closed picker starts no work",
  `DefaultAccountsImageComponentTest` "picker request is answered when no image is picked".
- The iOS picker delegate stays alive while the picker is open. Why: the picker keeps only a weak
  reference to its delegate, so a lost delegate never returns the image. Source: external:
  PHPickerViewController. Enforced by: none.

### Reading

- The reading message shows only when the reading lasts more than 300 ms, and only for the reading
  in progress. Why: a short reading must not flash a message. Source: user (criterion 5).
  Enforced by: `ShowReadingHandlerTest` "reading is shown after 300 ms", "reading is not shown
  before 300 ms", `DefaultAccountsImageComponentTest` "reading that ends sooner than 300 ms is never
  shown", "second reading is not shown by the timer of the first one".
- A large image is read in a smaller copy in memory. Why: a full-size decode of a large photo
  makes mAuth slow to respond. Source: user (spec edge cases). Enforced by: `ImageSizeTest` "wide
  image gets the longest side of the limit and keeps the ratio", `JvmQrImageReaderTest` "png larger
  than the limit with a qr code is read", `ImageThumbnailTest` "longest side of a large image is
  the limit".
- The reader gives all QR texts of the image, "no code" or "unreadable". Why: each outcome has its
  own sheet, and an image with more than one code needs all texts. Source: user (criteria 7, 10,
  13). Enforced by: `JvmQrImageReaderTest` "image with two qr codes gives both texts", "blank image
  has no code", "text file is unreadable", "missing file is unreadable", `ReadImageHandlerTest`
  "image with no code shows the no code problem", "file that cannot be read shows the unreadable
  problem".
- Desktop reads PNG, JPEG and WebP, also a file with the right extension and no image data as
  "unreadable". Why: the JDK image reader cannot read WebP. Source: user (criteria 3, 10, spec edge
  cases), external: JDK ImageIO. Enforced by: `JvmQrImageReaderTest` "png with a qr code is read",
  "webp with a qr code is read", "text file is unreadable".
- On iOS the reader tries a second detector when the first one fails or finds no code. Source:
  measured: 2026-10-30. Enforced by: `ChooseQrImageE2eTest` "testAccountIsAddedFromPickedImage" on
  iOS. See ADR 0020.

### Account code

- The first text that is an account code is saved; a text that is not, such as a Google
  Authenticator transfer code, counts as no account code. Source: user (criteria 8, 13, spec edge
  cases). Enforced by: `FindAccountHandlerTest` "first account text is forwarded to be saved",
  "texts that are not accounts show the not an account problem".
- An account code follows the same rules as in the scanner. Why: an image and a scan of one code
  must give the same account. Source: user (criterion 12). Enforced by: none.

### Save

- An account whose secret is already stored is not saved again and shows the duplicate sheet, with
  or without an issuer. Why (inferred): two accounts with one secret show the same codes twice.
  Source: user (criterion 9). Enforced by: `SaveAccountHandlerTest` "known secret is not saved
  again", "known secret shows the duplicate problem with the issuer", "known secret shows the
  duplicate problem without an issuer", `SqliteOtpDbTest` "known secret is not inserted and
  reported as known".
- A new account is saved at once with the values of the code, and the accounts screen scrolls to it,
  marks it and shows "Account added". Source: user (criterion 6). Enforced by:
  `SaveAccountHandlerTest` "account is saved with a generated id",
  `DefaultAccountsImageComponentTest` "added account is marked after an image is picked", "account
  added notification is posted after an image is picked".
- The duplicate check adds no schema change and no migration. See ADR 0021.

### Sheets

- Each problem shows its sheet with the texts and buttons of criteria 7 to 10. "Choose another
  image" opens the picker again; "Cancel", "Done", system back and the scrim close the sheet.
  Source: user (criteria 7 to 11). Enforced by: `AccountsImageUiTest` "noCodeSheetTitleIsDisplayed",
  "notAnAccountSheetTitleIsDisplayed", "unreadableSheetTitleIsDisplayed",
  "duplicateSheetTitleIsDisplayedWithTheIssuer", `DefaultAccountsImageComponentTest` "choose
  another image closes the problem and requests the picker", "problem goes away when it is
  dismissed".
- The sheets are bottom sheets on all platforms, also on desktop. Source: user (Design section of
  the spec). Enforced by: none.

### Privacy

- mAuth reads the image only in memory. It keeps, copies and sends no image and no file path. Why:
  the image holds the secret of the account. Source: user (security section of the spec).
  Enforced by: none.
- The QR text and the secret never go to logs, messages, sheets or the saved state for process
  death. Why: the secret generates the codes of the account. Source: user (security section of the
  spec). Enforced by: none.

### Desktop keys

See ADR 0022.

## Approach

A new core module holds the image picker and the QR image reader, one per platform (ADR 0020). The
database gets an insert that skips a known secret (ADR 0021). The accounts feature holds the image
flow: the add menu, the picker request, the reading message and the problem sheets, with no new
feature module and no new root destination. The desktop app shell maps Escape to back (ADR 0022).
The design system gets the image icon, a turning ring for the notification and an icon tone for the
sheet.

## Left to code

The API of the picker launcher, the picked image and the reader; the decode calls and the size
limit of the smaller copy on each platform; the store intents, state, labels and handlers; how the
accounts component maps the image state and posts the notification; the dependency wiring; the
module plugins and source sets; the error mapping beyond the invariants above.

## Assumptions

- The turning ring of the reading message stays still when the system asks for reduced motion. The
  spec does not say it. Enforced by: `FlatbirdSpinnerTest` "spinnerStaysStillWithReducedMotion".

## Decisions

- [0020. QR image reading in a core module, FileKit on desktop](../../decisions/0020-qr-image-module.md)
- [0021. Insert-if-new-secret in OtpDb](../../decisions/0021-otp-db-insert-if-new-secret.md)
- [0022. Escape is back on desktop](../../decisions/0022-desktop-escape-as-back.md)

## Risks

- The Photo Picker UI on the E2E emulator can change with Google Play updates. The Android gallery
  test tool finds the photo by its "Photo taken on" label.
- Skia is a transitive API of Compose Desktop, so a Compose update can move it.
- FileKit stays on its pinned version until the project moves to the Compose and Kotlin versions
  that newer releases need.
- The platform code of the image module counts against the coverage bound.
