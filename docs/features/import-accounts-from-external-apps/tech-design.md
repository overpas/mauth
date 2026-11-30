# Import accounts from Google Authenticator: technical design

## Constraints and invariants

The criteria numbers refer to the business spec.

### Transfer code format

- A transfer code is the text `otpauth-migration://offline?data=...`. The `data` value is
  percent-decoded with `+` kept, then decoded as Base64 with optional padding. Why: Google
  Authenticator writes the codes in this form, and a `+` read as a space damages the secret.
  Source: user (criterion 22), external: Google Authenticator export. Enforced by:
  `GoogleMigrationParserTest` "data without padding is read", "plus sign in data is kept".
- The data is a protobuf MigrationPayload: otp_parameters 1, version 2, batch_size 3,
  batch_index 4, batch_id 5. Each OtpParameters has secret 1, name 2, issuer 3, algorithm 4,
  digits 5, type 6, counter 7. Why: the field numbers belong to the format of the other app, so a
  change reads wrong accounts. Source: external: Google Authenticator export. Enforced by:
  `GoogleMigrationParserTest` "batch with two accounts keeps its position and accounts".
- Text that does not decode into a payload is "not a transfer code" and is not an error of the
  app. Why: the camera reads any QR code, so the input is not trusted. Source: user (criterion 11).
  Enforced by: `GoogleMigrationParserTest` "otpauth uri is not a transfer code", "bad base64 is not
  a transfer code", `OnCodeReadHandlerTest` "code with an index outside its size shows the not a
  transfer code notice".
- The codes of one export share the batch id. A code with another batch id is not kept. Source:
  user (criterion 12), external: Google Authenticator export. Enforced by: `OnCodeReadHandlerTest`
  "code from another export shows a notice and is not kept".

### Account mapping

- Each account takes its secret, name and issuer. A name `Issuer:name` with no issuer gives the
  issuer from the part before `:`. The period is 30 s, and only HOTP keeps the counter. Source: user
  (criterion 22). Enforced by: `GoogleMigrationParserTest` "name with issuer prefix and no issuer
  gives the issuer", "hotp account keeps its counter".
- A missing algorithm is SHA-1 and missing digits are 6. Source: user (criterion 22). Enforced by:
  none.
- MD5, an unknown type, an unknown digit count, an empty secret, or no name and no issuer make an
  account that mAuth cannot use. Source: user (criterion 23). Enforced by:
  `GoogleMigrationParserTest` "md5 algorithm is unsupported", "unknown type is unsupported", "empty
  secret is unsupported".

### Storage

- The import stores all ticked accounts in one transaction, as ordinary accounts with issuer, name,
  secret, type, algorithm, digits and counter. A failure stores none of them. Why: the user tries
  again with the same ticks, so a partial import adds the stored accounts twice. Source: user
  (criteria 19, 20). Enforced by: `SqliteOtpDbTest` "all otps inserted at once", "no otp is stored
  when one insert fails", `DefaultImportComponentTest` "import stores the ticked accounts", "failed
  import adds no account".

### Secrets in memory

- The transfer code text and the read secrets stay only in memory while the import screens are
  open. They never go to logs, notices or the saved state for process death. Why (inferred): they
  give access to all accounts of the user. Source: user (security section of the spec). Enforced by:
  `SecretTest` "the text form of a secret holds none of its bytes".
- For the saved state and process death, see ADR 0017.

### Camera access

- For the shared camera sheets and the grant, see ADR 0019.
- When camera access goes off while the scanner is open, the scanner closes and the read codes
  stay. Source: user (spec edge cases). Enforced by: `DefaultImportComponentTest` "scanner closes
  on resume when the camera access is off".

### Navigation and platforms

- The import is one root destination. "Scan QR code" and "Enter manually" open the same screens as
  the add menu, and a finished import returns to the accounts with the count. Source: user
  (criteria 4, 19, ADR 0017). Enforced by: `MainFlowImportNavigatorTest` "navigateToScan replaces
  Import with Scan in the main flow stack", "navigateToAddManually replaces Import with AddManual in
  the main flow stack", `DefaultImportComponentTest` "import posts the count as an account result", "import closes
  the import screen", `ObserveAccountResultsHandlerTest` "an imported accounts result is forwarded
  as the imported notification".
- The import shows only where the camera is supported, so desktop has no import. Source: user
  (criterion 25). Enforced by: `AccountsImageUiTest` "desktopMenuHasNoImportItem",
  `AccountsAddUiTest` "emptyListHidesTheImportButtonWhereTheCameraIsNotSupported",
  `JvmCameraAccessTest` "camera access is not supported".
- No feature depends on another feature; shared logic goes to core modules. Source: user
  (architecture reference). Enforced by: none.

## Approach

The flow, the transfer code library and the camera access are each one decision below. The parser
lives in the OTP core module, the batch insert in the database module, the shared camera access in
the camera core module, and the flow in its own add feature module. The code shows the current
shape.

## Left to code

The module layout and its test modules, the protobuf class names, the shape of the session store
state and its steps, how system back reaches the store, the navigator methods, the DI graph and
its dependency interfaces, and the split of tests between unit, UI and E2E.

## Decisions

- [0017. Import flow as one root destination](../../decisions/0017-import-flow-as-one-root-destination.md)
- [0018. Protobuf library for Google transfer codes](../../decisions/0018-protobuf-for-google-transfer-codes.md)
- [0019. Camera access store in core](../../decisions/0019-camera-access-store-in-core.md)

## Risks

- The protobuf library API is experimental, so an update of the library can break the parser.
- The emulator camera shows only the left part of the test image (measured: 2026-10-20), so the QR
  of the Android E2E image must stay in that part, otherwise the test reads no code.
- The iOS simulator has no camera, so no automated test scans a transfer code on iOS.
- A big export has dense QR codes, and the small analysis frame of the scanner may read them
  slowly.
