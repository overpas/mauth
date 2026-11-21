# Google Drive sync: technical design

## Context

mAuth keeps accounts in an encrypted SQLite database on Android and iOS and a plain one on desktop.
It has no network access, no background work and no secure storage on desktop. The accounts screen
has a "More" menu with "Export accounts", shown only with accounts. Root destinations are Decompose
configs with a child builder in the app shell.

## Design

### Modules

- `:core:network`: `NetworkClient.send(NetworkRequest): Result<NetworkResponse>` over Ktor (OkHttp,
  Darwin, Java engines). Failures: `NetworkException.NoConnection`, `Timeout`, `Http(status, body)`.
- `:core:serialization`: `JsonCodec` with `encode`/`decode` and `inline reified` extensions, bound
  over one `Json { ignoreUnknownKeys = true }`.
- `:core:work`: the background work (id, enabled check, run), a scheduler that starts with the
  Essenty `Lifecycle` and schedules or cancels a periodic work by id, and one scheduler per
  platform. Depends only on `:core:arch`, for the dispatcher qualifiers.
- `:core:google`: sign-in per platform (ADR 0028), the account store (e-mail), token storage, and a
  Drive API for the app data folder: find, download, upload (create or update), delete, and read
  the file version. Errors map to: no connection, no access (401, `invalid_grant`), storage full
  (403 `storageQuotaExceeded`), not found (404 or no file).
- `:core:sync`: the copy model, the merge, the sync run, the sync status store (last sync time, last
  error, "synced before"), and the background work of sync, enabled while an account is saved. The
  switch schedules the work periodically when it turns on and cancels it when it turns off.
- `:feature:sync` (+ `tags`, `ui-test`): the screen, its store and the two sheets.

### Data

- Migration 1 (ADR 0033): `OtpEntry.updatedAt`, table `RemovedOtpEntry`. Insert and update set
  `updatedAt`; delete records the removal in one transaction. The usage count increment does not
  change `updatedAt`.
- `OtpDb` gets two sync calls: one reads all entries with `updatedAt` and all removals; one applies
  a merge result in one transaction and keeps the given timestamps, so applied changes do not look
  new. No change flow is added.
- Desktop opens the database with the schema-aware `JdbcSqliteDriver`, so it migrates by
  `user_version`.

### Copy and merge

- `mauth-sync.json`: `formatVersion`, `accounts` (id, issuer, name, Base32 secret, type, algorithm,
  digits, period, counter, note, `updatedAt`), `removed` (id, `removedAt`). No usage counts.
- A copy with a higher `formatVersion` stops the sync with "newer mAuth".
- Merge per id: the later of `updatedAt` and `removedAt` wins; for an id on both sides the counter
  is the maximum. On the first sync of a device, a local account with the same secret as a copy
  account takes the copy id.
- Run: download (or none), merge, apply locally, upload, then read the version again; if another
  device wrote in between, run the merge again, at most three times. A failure changes nothing on
  the device.
- A device that synced before and finds no copy turns sync off and stores the "copy deleted" error.

### Scheduling (ADR 0030)

- Each platform entry point owns the coroutine scope that starts the scheduler, on the computation
  dispatcher; only the lifecycle observer runs on the main dispatcher.
- Android: WorkManager (`androidx.work`), a `CoroutineWorker` that gets the works from the app graph
  through a `WorkerFactory`; the application starts the scheduler with the `ProcessLifecycleOwner`
  lifecycle; network constraint; the daily run first runs one day after it is scheduled.
- iOS: `BGTaskScheduler` registration and an `Info.plist` identifier; `beginBackgroundTask` for the
  background run. The app delegate starts the scheduler undispatched at launch with
  `ApplicationLifecycle`, so the handlers are registered before launch ends.
- Desktop: `main` starts the scheduler with the window lifecycle; a work that is enabled at start
  runs once.

### UI and navigation

- Accounts: "More" shows with and without accounts; "Google Drive sync" item; navigator method
  `openGoogleDriveSync()`.
- Root: config `GoogleDriveSync` with a child builder; back pops.
- `:feature:sync` store: intents for the switch, the two sheets, "Sign in again" and back; state
  read from the account store and the sync status store when the screen resumes and after each
  action. Turning on signs in, stores the account, shows the switch on, then runs the first sync
  and reads the state again. Turning off clears the account and, for "Delete", deletes the copy
  first.

### Libraries

Ktor client (core, OkHttp, Darwin, Java), `androidx.work:work-runtime`,
`androidx.lifecycle:lifecycle-process`, `com.google.android.gms:play-services-auth`,
`com.github.javakeyring:java-keyring`.

## Decisions

- [0026. Modules of Google Drive sync](../../decisions/0026-google-drive-sync-modules.md)
- [0027. Ktor network client with kotlin.Result](../../decisions/0027-ktor-network-client.md)
- [0028. Google sign-in per platform](../../decisions/0028-google-sign-in-per-platform.md)
- [0029. Desktop keeps the Google token in the OS keychain](../../decisions/0029-desktop-token-in-os-keychain.md)
- [0030. The switch schedules background work and the app lifecycle runs it](../../decisions/0030-background-work-reads-its-state.md)
- [0031. JSON copy format and a serialization module](../../decisions/0031-json-codec-module.md)
- [0032. Google client ids from local.properties](../../decisions/0032-google-client-ids-from-local-properties.md)
- [0033. Change timestamps and removal records for sync](../../decisions/0033-account-change-timestamps.md)

## Risks

- Device clocks decide last-writer-wins; a wrong clock can lose a change.
- Real sign-in and Drive calls are not covered by automated tests; they need a manual check with a
  real Google Cloud project.
- iOS runs the daily task only when the system allows.
- Linux desktops without a Secret Service cannot keep the token.
