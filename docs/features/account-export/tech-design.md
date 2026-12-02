# Account export: technical design

## Constraints and invariants

The criteria numbers refer to the business spec.

### Transfer code format

- Each code is the text `otpauth-migration://offline?data=<payload>` of the Google Authenticator
  transfer format. The payload holds, for each account, the issuer, the name, the secret key, the
  type, the algorithm, the digits and, for a counter-based account, the counter. Why: the other
  app reads only this format. Source: user (criterion 12), external: Google Authenticator transfer
  format. Enforced by: `GoogleMigrationEncoderTest` "text has the transfer code prefix", "totp
  account survives the round trip", "hotp account keeps its counter in the round trip".
- The import of mAuth reads each code of an export and gives the same accounts, also for a name
  with a colon, an account with no issuer and an account with no name. Why: a code that mAuth
  cannot read back is a damaged export. Source: user (criterion 13). Enforced by:
  `GoogleMigrationEncoderTest` "name with a colon survives the round trip", "account without
  issuer survives the round trip", "account without name survives the round trip".
- The data value is percent-encoded, so it has no character that needs escaping in a query. Why:
  a scanner that reads the text as a URL changes such characters and damages the payload. Source:
  external: URI query syntax. Enforced by: `GoogleMigrationEncoderTest` "data value has no
  characters that need escaping in a query".
- One code holds at most 10 accounts. All codes of one export carry the same export id, their
  index and the total count. Source: user (criteria 7, 12). Enforced by:
  `GoogleMigrationEncoderTest` "24 accounts give 3 codes of 10 and 10 and 4 accounts", "24
  accounts give codes with one batch id".
- The name field is the label of an otpauth URI, `issuer:name`. Why: other apps read it as that
  label and drop the issuer prefix before the colon. Source: user (doc review). Enforced by: none.
- The payload has format version 1. Why: other apps accept that version. Source: user (doc
  review). Enforced by: none.
- Each export gets a new random export id. Why: an app that groups the codes by that id keeps two
  exports apart. Source: user (doc review). Enforced by: none.

### Accounts in the codes

- A code holds only accounts with 6 or 8 digits, and time-based accounts only with a 30 s period.
  The other accounts show under "Cannot be exported". Why: the format knows only 6 or 8 digits and
  has no period field, so the other app makes wrong codes for other accounts. Source: user
  (criterion 6), external: Google Authenticator transfer format. Enforced by:
  `TransferExportabilityTest` "totp with 60 seconds is not exportable", "totp with 7 digits is not
  exportable", "hotp with 6 digits is exportable", `ExportStateMapperTest` "other accounts become
  unavailable items".
- Only the ticked accounts go into the codes. Source: user (criteria 5, 7). Enforced by:
  `OnConfirmWarningClickHandlerTest` "codes carry the ticked accounts", "unticked accounts stay out
  of the codes".
- The export reads the accounts and changes none of them. Source: user (criterion 11, scope).
  Enforced by: none.

### Secrets

- The codes show only after the warning sheet, and each new export asks again. Source: user
  (criterion 8, security section of the spec). Enforced by: `OnShowCodesClickHandlerTest`
  "warning opens when an account is ticked", `ExportWarningUiTest` "confirmOpensTheCodes".
- The secret keys and the code texts stay only in memory while the export is open. They never go
  to the saved state for process death, to a file, to a log or over the network. Why: anyone who
  reads them can make the sign-in codes of the user. Source: user (security section of the spec).
  Enforced by: none.
- The text form of a secret and of a code config shows none of the secret bytes. Why: a logged
  state then holds no secret. Source: user (security section of the spec). Enforced by:
  `SecretTest` "the text form of a secret holds none of its bytes", "the text form of a totp config
  holds none of the secret bytes", "the text form of a hotp config holds none of the secret bytes".
- The text form of a code text shows none of its payload. Why: the payload holds the secret keys.
  Source: user (security section of the spec). Enforced by: none.

### Navigation and session

See ADR 0023.

### QR code drawing

See ADR 0024.

### Screen protection

See ADR 0025.

## Approach

The export flow, the QR drawing and the screen protection are each one decision below. The
encoder sits next to the transfer code parser of the import and reuses its protobuf model
(ADR 0018). The code of the OTP, design and export modules and of the root navigation shows the
current shape.

## Left to code

The module and package layout, the DI wiring, the store intents and state, the order of the
accounts across the codes, the way the accounts screen opens the export, the strings and the UI
layout beyond the business spec.

## Decisions

- [0023. Export flow as one root destination](../../decisions/0023-export-flow-as-one-root-destination.md)
- [0024. qrose encoder for QR codes](../../decisions/0024-qrose-encoder-for-qr-codes.md)
- [0025. SecureContent composable for secret screens](../../decisions/0025-secure-content-composable.md)

## Risks

- A dense code of 10 accounts with long names can be hard to scan from a small phone screen.
- The E2E tests cannot read the QR code; they check only that it shows.
- No automated test checks the scan of the codes by another app. It needs a manual check.
