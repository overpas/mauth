# Account export: technical design

## Context

`:core:otp` reads Google Authenticator transfer codes with `GoogleMigrationParser`, built on the
internal protobuf classes `MigrationPayload` and `MigrationOtpParameters` (ADR 0018). `OtpDb` gives
all entries; no schema change is needed. The import is one root destination with a session store in
the `InstanceKeeper` (ADR 0017). Nothing in the project writes a QR code, and no screen blocks
capture. The accounts screen has a title bar with a search action only.

## Design

- Encoding: `:core:otp` gets a public `GoogleMigrationEncoder` that splits exportable accounts into
  payloads of at most 10, with version 1, one random batch id per export, batch size and batch index,
  encodes them with the existing protobuf classes (algorithm, digits and type codes are the reverse of
  the parser mapping; the name is `Issuer:name` when both exist), then Base64 and percent-encodes the
  `data` value of `otpauth-migration://offline?data=...`. An exportability check in `:core:otp`
  accepts 6 or 8 digits and, for TOTP, a 30 s period.
- Module: new `:feature:export` with `tags` and `ui-test`, a `kmp-compose-lib` with Metro, like
  `:feature:add:importing`.
- State: the export component owns a session store kept in the `InstanceKeeper` (accounts with their
  secrets, exportable and not, ticks, the built codes, the current code index, the warning flag). It
  is never in the `StateKeeper`.
- Navigation: root `Config.Export`; inside, the session store holds the step (Pick, Choose, Codes)
  and the warning flag, and the UI shows them from the component state. `ExportNavigator.close()`
  is implemented by `RootExportNavigator`. The accounts feature gets a `more` store and
  `AccountsNavigator.navigateToExport()`, implemented in `RootAccountsNavigator`.
- DI: `ExportGraph` with `ExportAppDependencies` (store factory, dispatchers, `OtpDb`, encoder) and
  `ExportRootDependencies` (navigator), provided by `AppGraphProviders` and `RootGraphProviders`, and
  an `ExportChildBuilder`. No new AppScope graph.
- UI: `:core:design` gets `FlatbirdQrCode` on `qrose-encoder-matrix` (ADR 0024) and `SecureContent`
  (ADR 0025), plus the "More" icon button and menu if the design system lacks them. Strings go to
  `:core:strings`.
- Tests: encoder round trip with `GoogleMigrationParser`, exportability, batching and handler tests
  in `commonTest`; UI tests of each screen and of `SecureContent`'s cover; E2E on desktop, Android and
  iOS from the "More" menu to the first code, with the account added through "Enter manually".
- Security: the secrets and the code texts stay in memory in the session store; nothing goes to logs,
  notifications or the state keeper. `Secret` prints redacted.

## Decisions

- [0023. Export flow as one root destination](../../decisions/0023-export-flow-as-one-root-destination.md)
- [0024. qrose encoder for QR codes](../../decisions/0024-qrose-encoder-for-qr-codes.md)
- [0025. SecureContent composable for secret screens](../../decisions/0025-secure-content-composable.md)

## Risks

- `qrose-encoder-matrix` is new to the project; its exact API comes from its 1.3.1 sources.
- A dense code of 10 accounts with long names may be hard to scan from a small phone screen.
- On desktop the code hides while the window has no focus.
- The E2E tests cannot read the QR code; they check that it shows.
