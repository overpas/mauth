# Import accounts from Google Authenticator: technical design

## Context

The QR scanner is a root destination in `:feature:add:scan`, built on `:core:camera`
(`QrCameraPreview`, `rememberCameraAccessRequest`) and `CameraAccess` in `:core:platform`. The
camera-access sheets and their logic live in the accounts `add` store. `:core:otp` parses only
`otpauth://`. `OtpDb` inserts one entry at a time and has no transaction API. No protobuf library
exists. Desktop is excluded at run time through `CameraAccess.isSupported`.

## Design

- Modules: new `:feature:add:importing` with `tags` and `ui-test`, a `kmp-compose-lib` with Metro.
  No feature depends on another feature.
- Parsing: `:core:otp` `GoogleMigrationParser` decodes the `data` value (percent-decoded with `+`
  kept, Base64 with optional padding) into internal `@Serializable` protobuf classes
  (`MigrationPayload`: otp_parameters 1, version 2, batch_size 3, batch_index 4, batch_id 5;
  `OtpParameters`: secret 1, name 2, issuer 3, algorithm 4, digits 5, type 6, counter 7) with
  kotlinx-serialization-protobuf, and maps them to supported or unsupported accounts.
- Data: `OtpDb.insertAll(List<OtpInfo>)` in one SQLDelight transaction. No schema change.
- Camera access: `:core:camera` holds a camera-access store (rationale and off sheets, request,
  result, open settings, manual entry) with its handlers, a binding container that feature graphs
  include, and the composable sheets. The accounts component and the import component each own an
  instance.
- State: the import component owns the camera-access store and a session store (read batches by
  index, batch id and size, the scanner notice, the last read text, ticks, saving flag, review
  error). The session store is kept in the `InstanceKeeper` and never in the `StateKeeper`.
- Navigation: root `Config.Import`; inside, the session store holds the step (Pick, GoogleSteps,
  TransferScanner, Review) and the missing-code flag, and the UI shows them from the import and
  scanner component states. System back goes to the session store as an intent. `ImportNavigator`:
  `close`, `navigateToScan`, `navigateToAddManually`, `onImported(count)`, implemented by
  `RootImportNavigator` like `RootScanNavigator`.
- DI: `ImportGraph` with `ImportAppDependencies` (store factory, dispatchers, `OtpDb`,
  `IdGenerator`, `CameraAccess`, parser) and `ImportRootDependencies` (navigator), provided by
  `AppGraphProviders` and `RootGraphProviders`. No new AppScope graph.
- Tests: parser and handler tests in `commonTest`, UI tests drive `onCodeRead` on the component,
  Android E2E scans a committed transfer-code image through `BackCameraImage`, iOS E2E covers the
  path to the scanner and its camera error.
- Security: the transfer text and the secrets stay in memory in the session store; nothing goes
  to logs, notices or the state keeper. `Secret` prints redacted.

## Decisions

- [0017. Import flow as one root destination](../../decisions/0017-import-flow-as-one-root-destination.md)
- [0018. Protobuf library for Google transfer codes](../../decisions/0018-protobuf-for-google-transfer-codes.md)
- [0019. Camera access store in core](../../decisions/0019-camera-access-store-in-core.md)

## Risks

- kotlinx-serialization-protobuf is `@ExperimentalSerializationApi`; it needs `@OptIn`.
- Moving the camera-access logic touches working accounts code and its tests and page objects.
- The emulator camera sees only the left part of the image; the QR must stay inside it.
- A big Google export has dense QR codes; the 640x480 analysis frame may read them slowly.
