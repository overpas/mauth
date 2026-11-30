# Add account by QR code scan: technical design

## Constraints and invariants

The criteria numbers refer to the business spec.

### Reading the code

- The parse of an account code follows criteria 17 and 18 and the edge cases on the issuer and on
  the decoding. Why (inferred): a code that the parse accepts with wrong values saves an account
  that shows wrong codes. Source: user (criteria 17, 18). Enforced by: `OtpAuthUriParserTest`.
- Google Authenticator transfer codes and all other texts are not account codes. Source: user
  (spec edge cases). Enforced by: `OtpAuthUriParserTest` "migration uri is not an account", "plain
  text is not an account".

### Save and duplicates

- A code whose secret key is already stored saves nothing and shows the duplicate notice with the
  issuer and the name only. Source: user (criterion 13). Enforced by: `SaveAccountHandlerTest`
  "duplicate account is not inserted", "account with a known secret shows the duplicate notice",
  "duplicate notice has no issuer when the code has none".
- While one code is saved, the scanner ignores all other reads. Why: the duplicate check and the
  insert are two steps, so two saves at the same time can store one account twice. Source: user
  (criterion 13). Enforced by: `OnCodeReadHandlerTest` "a code is ignored while another one is
  saved".
- The same text read again does nothing. A failed save forgets the text, so the user can scan the
  same code again. Source: user (criterion 14, spec edge cases). Enforced by:
  `OnCodeReadHandlerTest` "the same text read again is ignored", `ScanStoreTest` "a failed save
  shows its notice and forgets the read code".
- The feature changes no database schema and needs no migration. Why: stored entries can already
  share a secret key, see [ADR 0021](../../decisions/0021-otp-db-insert-if-new-secret.md). Source:
  user (ADR 0021). Enforced by: none.

### Navigation

- The scanner is a root destination. The accounts screen opens it only when camera access is on.
  Source: user (criteria 3, 6, 7). Enforced by: `AccountsAddUiTest`
  "scanMenuItemNavigatesToTheScannerWhenTheCameraAccessIsOn", `OnScanClickHandlerTest` "access is
  not granted when the camera was never asked", "access is not granted when the access is denied".
- Close and back in the scanner return to the accounts screen and leave one entry on the stack.
  Source: user (criterion 16). Enforced by: `MainFlowScanNavigatorTest` "close returns to Accounts in
  the main flow stack", "close leaves a single entry on the stack".
- "Enter manually" in the scanner replaces the scanner with the manual add screen, so back returns
  to the accounts screen. Source: user (criterion 15). Enforced by: `MainFlowScanNavigatorTest`
  "navigateToAddManually replaces Scan with AddManual in the main flow stack".
- A saved account returns to the accounts screen with the id of the account. The accounts screen
  marks that account until the "Account added" message goes away. Source: user (criterion 11).
  Enforced by: `DefaultScanComponentTest` "account code is saved and posted as an account
  result", "an added account closes the scanner", `ObserveAccountResultsHandlerTest` "an added
  account result is forwarded as the added notification",
  `DefaultAccountsComponentStateTest` "added account is marked", "mark goes away with the
  announcement".
- An open scanner comes back on top of the accounts screen after process death. Why: the root
  stack is saved state. Source: user (ADR 0013). Enforced by: `RootStackRestoreTest` "restored
  stack keeps Scan on top of Accounts".
- The scanner closes when it resumes and camera access is not on. Source: user (spec edge cases).
  Enforced by: `OnResumeHandlerTest` "scanner closes when the access is denied", "scanner closes
  when the access was never asked".

### Platforms

- Desktop has no camera access, so no scan option shows there. Source: user (criterion 19).
  Enforced by: `JvmCameraAccessTest` "camera access is not supported", `AccountsImageUiTest`
  "desktopMenuHasNoScanItem".
- The torch button shows only on a device with a torch, and a torch that goes away turns off.
  Source: user (criterion 10). Enforced by: `ScanUiTest`
  "torchButtonIsHiddenWhenTheDeviceHasNoTorch", `ScanStoreTest` "a torch that goes away turns off".
- The Android app declares the camera permission and marks the camera feature as not required.
  Why: without the permission no prompt shows, and a required feature hides the app from devices
  with no camera. Source: external: Android manifest and Google Play filters. Enforced by: none.
- The iOS app has a camera usage text. Why: iOS stops an app that asks for the camera with no usage
  text. Source: external: iOS privacy keys. Enforced by: none.

### Security and privacy

- The camera picture stays in memory while the scanner is open. Nothing records, keeps or sends a
  picture. Source: user (spec Security and privacy). Enforced by: none.
- The QR text and the secret key never go to logs, to messages or to the saved state. Why
  (inferred): the secret key gives the codes of the account. Source: user (spec Security and
  privacy). Enforced by: none.

### E2E tests

- The apps have no fake camera and no test seam; the E2E tests use only the real paths. Source:
  user (ADR 0016). Enforced by: none.
- The Android E2E tests run on the emulator of the E2E script, with 4 cores and 4 GB RAM. Why: on
  a 1-core, 2 GB emulator one idle wait took longer than the 2 s life of the "Account added"
  message, so the scan test waits for the scanner to close instead. Source: measured: 2026-10-20.
  Enforced by: none.
- The scan E2E tests wait up to 15 s for a read. Why: on a 1-core emulator the result showed 2.5 s
  to 4 s after the tap on "Scan QR code", so a shorter wait fails on a slow emulator. Source:
  measured: 2026-10-20. Enforced by: none.

## Approach

The camera lives in a core module ([ADR 0014](../../decisions/0014-qr-camera-module.md)). Camera
access is a platform service, and the system prompt is a UI launcher
([ADR 0016](../../decisions/0016-camera-access-service-and-ui-launcher.md)); the store for the
access sheets later moved to the camera module
([ADR 0019](../../decisions/0019-camera-access-store-in-core.md)). The scanner is a root
destination, which replaces [ADR 0015](../../decisions/0015-scanner-as-accounts-child.md). The
code of the scan feature, the camera, platform and OTP core modules, the database, the design
system and the root navigation shows the current shape.

## Left to code

The module layout, the parser result type, the database query for the duplicate check, the store
state and notice kinds, the composable signatures, the split of the design system components, the
camera view setup per platform, the dependency wiring, and the setup and cleanup steps of the E2E
tests.

## Decisions

- [0014. QR camera in a core module](../../decisions/0014-qr-camera-module.md)
- [0015. Scanner as a child of the accounts screen](../../decisions/0015-scanner-as-accounts-child.md)
  (superseded)
- [0016. Camera access as a service, the prompt as a UI launcher](../../decisions/0016-camera-access-service-and-ui-launcher.md)

## Risks

- The iOS camera delegate must be an Objective-C object that the view keeps alive for the whole
  session, or else the reads stop.
- The camera code on the platforms runs in no unit test and counts against the coverage bound; the
  user chose no exclusion.
- The emulator shows only a part of the camera image. A QR code outside that part fails the Android
  scan E2E tests.
- No iOS E2E test covers a live scan, because the simulator has no camera; the Compose UI tests
  cover scan to save there.
