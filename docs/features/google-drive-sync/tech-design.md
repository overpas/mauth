# Google Drive sync: technical design

## Context

mAuth keeps accounts in an encrypted SQLite database on Android and iOS and a plain one on desktop.
It has no network access, no background work and no secure storage on desktop. The accounts screen
has a "More" menu with "Export accounts", shown only with accounts. Root destinations are Decompose
configs with a child builder in the app shell.

## Design

### Modules

- `:core:network`: `NetworkClient.send(NetworkRequest): Result<NetworkResponse>` over Ktor (OkHttp,
  Darwin, Java engines). Failures: `NetworkException.NoConnection`, `Timeout`, `Http(status, body)`
  and `Unknown` for an answer that the client cannot handle. An unexpected exception is not a
  failure value.
- `:core:serialization`: `JsonCodec` with `encode`/`decode` and `inline reified` extensions, bound
  over one `Json { ignoreUnknownKeys = true }`.
- `:core:work`: the background work (id, enabled check, run), a scheduler that starts with the
  Essenty `Lifecycle` and schedules or cancels a periodic work by id, and one scheduler per
  platform. Depends only on `:core:arch`, for the dispatcher qualifiers.
- `:core:google`: sign-in per platform (ADR 0028), the session of a signed-in account, the account
  store (e-mail), token storage, and a Drive API for the app data folder: find, download, upload
  (create or update), delete, and read the state of a file. A sign-in starts with a step: the
  platform needs the consent of the user on the screen, or the account is signed in. A token and an
  account have their own types. A sign-in that the user cancels or does not allow is no access; a
  browser that fails or an answer of Google that the sign-in did not ask for is unknown. The sign-in
  gives the account of a consent token. The sign-in checks the scopes that Google granted; without
  the scope of the app data folder it is no access and keeps no token. A new sign-in for a known
  account accepts only that account: Play services gets the account, and the browser sign-in fails
  as unknown for another one. The desktop waits for the browser on a local port with one deadline of
  five minutes; a connection that sends nothing or is not the answer of Google does not end the
  wait. The end of a session only forgets the account on this device and never revokes the access,
  because a revoke makes the tokens of all clients of the project invalid. Because the access stays,
  the Android sign-in with no account asks for the account picker; without it Play services signs in
  the last account silently. A 401 of Drive drops the access token, also from the Play services
  cache, and the request runs once more with a new token. A token that the user info request rejects
  at a sign-in is dropped too. Errors map to: no connection (only a connection failure or a
  timeout), no access (401, `invalid_grant`, 403 without a limit reason), storage full (403
  `storageQuotaExceeded`), not found (404), unknown (all other failures, such as 403 with the reason
  of a rate, daily or item creation limit, 5xx or an answer that is not the expected JSON). A Play
  services failure maps by its status code: a network error or a timeout is no connection; a needed
  sign-in or consent, an account that is not valid and a cancellation are no access; all others are
  unknown.
- `:core:storage`: the secure storage of the platform for a small secret, under a service name, with
  one contract in common code: read, write and remove a text by its key, each with a `Result`. It
  hides an encrypted data store with a keystore key on Android, the Keychain on iOS and the operating
  system keychain on desktop (ADR 0029). The database key uses it on Android and iOS, the refresh
  token on iOS and desktop.
- `:core:sync`: the Drive backup (the `mauth-sync.json` file; the feature can only delete it), the
  merge, the sync run, the sync status store (last sync time, last error, "synced before"), a
  read-only overview of the account and the status with the time of the reading, and the background
  work of sync, enabled while an account is saved. The switch schedules the work periodically when
  it turns on and cancels it when it turns off; a run that finds no backup gives the switch the
  error as the reason. To turn on the account that is already on clears only the error; to turn on
  another account or to turn off also clears the last sync time. To turn on with no account or
  another account on also forgets the removals of the device, because the next sync is a first sync.
  One lock covers a run, and the deletion of the backup together with its turn-off, so a run cannot
  upload the backup again. A turn-off that started always ends, also when its caller is cancelled.
  Each of these parts has its own package.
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

### Drive backup and merge

- `mauth-sync.json`: `formatVersion`, `accounts` (id, issuer, name, Base32 secret, type, algorithm,
  digits, period, counter, note, `updatedAt`), `removed` (id, `removedAt`). No usage counts.
- A backup with a higher `formatVersion` stops the sync with "newer mAuth".
- The backup is read as a whole or not at all, so an upload never drops an account. An unknown type
  or algorithm stops the sync with "newer mAuth". A file that is not JSON of the format, a secret
  that is empty or not Base32, digits outside 1-10, a period that is not positive or a negative
  counter stops it with "damaged". Nothing is written then. The deletion of the backup does not read
  it, so it also works for a damaged backup. The limits of a code live in `:core:otp`; a stored or
  imported code has the same limits.
- Merge per id: the later of `updatedAt` and `removedAt` wins; for an id on both sides the counter
  is the maximum. When two accounts have the same `updatedAt`, the backup wins, so the devices
  become equal; an account and a removal of the same time keep the account. At each sync a local
  account with the same secret as a backup account takes the backup id, unless one of the two ids is
  already on the other side.
- The first sync of a device keeps each account of the device, also when the backup has a removal of
  its id, and takes a time for it that is not before that removal.
- Run: download the backup, then take one of four paths. No backup after an earlier sync: the backup
  was deleted. No backup and no earlier sync: the first upload. A backup and nothing to upload:
  apply the merge on the device only. A backup and changes to upload: read the revision of its
  content, upload only if it is still the downloaded one, then read the revision again. After a
  first upload, find the files again: the oldest file is the backup, so when an older file exists,
  delete the new one. If another device wrote in between, Drive gives no revision, an older file
  exists or an account of the device changed, run the merge again, at most three times in all. The
  revision is the Drive head revision, which only a change of the content changes; the Drive version
  also counts changes that the server makes itself. An attempt only reports its outcome; the run
  counts the attempts. After the third conflict the run fails with the "conflict" error and records
  no success, so the device has not "synced before" because of it. A failure changes nothing on the
  device.
- A device that synced before and finds no backup turns sync off and stores the "backup deleted"
  error. A backup file that is not found at the download is no backup; one that is not found at the
  deletion is deleted.
- Only a connection failure or a timeout is the "no connection" error. All failures without their
  own error are the "unknown" error.

### Scheduling (ADR 0030)

- Each platform entry point owns the coroutine scope that starts the scheduler, on the computation
  dispatcher; only the lifecycle observer runs on the main dispatcher.
- Android: WorkManager (`androidx.work`), a `CoroutineWorker` that gets the works from the app graph
  through a `WorkerFactory`; the application starts the scheduler with the `ProcessLifecycleOwner`
  lifecycle; network constraint; the daily run first runs one day after it is scheduled. A new
  background run replaces one that did not end.
- iOS: `BGTaskScheduler` registration and an `Info.plist` identifier; `beginBackgroundTask` for the
  background run. The app delegate starts the scheduler undispatched at launch with
  `ApplicationLifecycle`, in a scope that it owns and passes in, so the handlers are registered before launch ends.
- Desktop: `main` starts the scheduler with the window lifecycle; a work that is enabled at start
  runs once.
- The settings of the desktop app are in the app data folder, beside the database.

### UI and navigation

- Accounts: "More" shows with and without accounts; "Google Drive sync" item; navigator method
  `openGoogleDriveSync()`.
- Root: config `GoogleDriveSync` with a child builder; back pops.
- `:feature:sync` store: intents for the switch, the two sheets, "Sign in again" and back; state
  read from the sync overview when the screen resumes and after each action, with no polling: the
  time of the last sync is compared with the current time at that read. The UI makes the text of a
  sync in the last hour with the Human-Readable library and the other texts from string resources.
  The request for the consent is cleared when the consent shows, so a new screen does not show it
  again. Turning on signs in, stores the account, shows the switch on, then asks the work scheduler
  to run the first sync now, waits for it and reads the state again. Turning off clears the account
  and, for "Delete", deletes the backup first, as one step. A failed deletion turns nothing off; the
  store keeps it as a state of the step that confirms the deletion, until the next try or until the
  step closes. The store and the UI state name the steps of the turn-off decision; the UI shows a
  sheet for each step. Only the store and its handlers use the store types; other classes of the
  feature give domain values.

### Libraries

Ktor client (core, OkHttp, Darwin, Java), `androidx.work:work-runtime`,
`androidx.lifecycle:lifecycle-process`, `com.google.android.gms:play-services-auth`,
`com.github.javakeyring:java-keyring`, `nl.jacobras:Human-Readable`. The desktop package names the
Java runtime modules that its libraries need, such as `java.net.http` and `java.sql`.

## Decisions

- [0026. Modules of Google Drive sync](../../decisions/0026-google-drive-sync-modules.md)
- [0027. Ktor network client with kotlin.Result](../../decisions/0027-ktor-network-client.md)
- [0028. Google sign-in per platform](../../decisions/0028-google-sign-in-per-platform.md)
- [0029. Desktop keeps the Google token in the OS keychain](../../decisions/0029-desktop-token-in-os-keychain.md)
- [0030. The switch schedules background work and the app lifecycle runs it](../../decisions/0030-background-work-reads-its-state.md)
- [0031. JSON backup format and a serialization module](../../decisions/0031-json-codec-module.md)
- [0032. Google client ids from local.properties](../../decisions/0032-google-client-ids-from-local-properties.md)
- [0033. Change timestamps and removal records for sync](../../decisions/0033-account-change-timestamps.md)

## Risks

- Device clocks decide last-writer-wins; a wrong clock can lose a change.
- Drive has no conditional update, so another device can write between the check of the revision
  and the upload. That device then finds another revision and sends its change again at its next
  try or sync.
- The Human-Readable text follows the language of the system.
- Real sign-in and Drive calls are not covered by automated tests; they need a manual check with a
  real Google Cloud project.
- iOS runs the daily task only when the system allows.
- Linux desktops without a Secret Service cannot keep the token.
