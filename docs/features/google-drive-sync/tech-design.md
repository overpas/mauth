# Google Drive sync: technical design

## Constraints and invariants

The criteria numbers refer to the business spec.

### Backup format

- The backup is one file, `mauth-sync.json`, in the app data folder of Drive. It holds a format
  version, the accounts (id, issuer, name, Base32 secret, type, algorithm, digits, period, counter,
  note, change time) and the removals (id, removal time), and no usage counts. Why: the file
  persists across app versions, so an older version reads what a newer one wrote; a change of the
  fields without a new format version makes it a damaged backup there. Source: user (ADR 0031,
  criterion 10). Enforced by: `DriveBackupMapperTest`.
- A change of the format needs a new format version and a new decision. A backup of a higher
  format version, or with an account type or algorithm that this version does not know, stops the
  sync as "newer". Source: user (criterion 18). Enforced by: `SyncWorkTest` "a backup of a newer
  version stops the sync", `DriveBackupMapperTest` "an account of an unknown type is of a newer
  version".

### Data safety

- A backup is read whole or not at all. An unreadable or damaged backup stops the sync and writes
  nothing. Why: an upload after a partial read drops accounts. Source: user (criteria 18, 19, 22).
  Enforced by: `SyncWorkFailureTest` "a backup with a damaged account is not changed".
- A failed run changes nothing on the device. Source: user (criterion 19). Enforced by:
  `SyncWorkTest` "a failed upload leaves the accounts of the device unchanged".
- A run and the delete-and-turn-off never interleave, so a run cannot upload a deleted backup
  again. Source: user (criterion 13). Enforced by: `DefaultDriveBackupEraserTest` "the deletion
  waits for the run in progress and removes its upload".
- The deletion of the backup does not read it, so it also works for a damaged backup. A backup
  that is already gone at the deletion counts as deleted. Source: user (criteria 13, 22).
  Enforced by: `DefaultDriveBackupRepositoryTest` "a damaged backup can be deleted", "a backup that
  is already gone is deleted".
- Each change of an account and each removal records its time in the same transaction as the
  change. A sync that applies a merge keeps the given times, so applied changes do not look new.
  Why: the merge needs both times. Source: user (ADR 0033). Enforced by: `SqliteOtpSyncDbTest`.
- The desktop database migrates by its user version, also for a file of the first version. Why:
  desktop users keep their database across versions. Source: user (ADR 0033). Enforced by:
  `DriverFactoryMigrationTest`.

### Accounts of the switch

- To turn on with another account, or after a turn-off, clears the last sync time and forgets the
  removals of the device. Why: the next sync is a first sync, and the removals of one Google
  account must not go into the backup of another. Source: user (spec edge cases on turn off and on
  again). Enforced by: `DefaultSyncSwitchTest` "turn on with another account clears the last sync
  and the error", "turn on forgets the removals from the time before".
- To turn on the account that is already on clears only the error. Source: user (criterion 16).
  Enforced by: `DefaultSyncSwitchTest` "turn on with the same account keeps the last sync and
  clears the error".
- A device that synced before and finds no backup turns sync off with the "backup deleted" error.
  A backup that is gone at the download is no backup. Source: user (criterion 14). Enforced by:
  `SyncPlannerTest` "no backup after an earlier sync means the backup was deleted",
  `SyncWorkFailureTest` "a backup that disappears before the download turns sync off".

### Merge

- Per account, the later change wins; for a counter on both sides, the higher counter wins.
  Source: user (criterion 9). Enforced by: `SnapshotMergerTest` "the later change wins", "the
  counter is the higher one".
- The first sync of a device keeps each of its accounts, also against a removal in the backup, and
  gives it a time that is not before that removal. Why: without that time, the next sync removes
  the account again. Source: user (criterion 6). Enforced by: `SnapshotMergerTest` "a first sync
  keeps an account that the backup removed".
- A local account with the same secret as a backup account takes the backup id, unless one of the
  two ids is already on the other side. Why (inferred): two accounts with the same secret become
  one, but two accounts that are both in the backup stay two. Source: user (criterion 6).
  Enforced by: `SnapshotMergerTest` "a first sync takes the backup id for an account with the same
  secret", "two accounts with the same secret in the backup stay two accounts".

### Conflicts

- Another device can write between the download and the upload. The run detects it, merges again
  and gives up after a bounded number of tries with the "conflict" error. A run that gives up is not
  a success, so a first sync stays a first sync. Source: user (criterion 21 and its edge case).
  Enforced by: `SyncWorkConflictTest`, `SyncWorkTest` "the run merges at most three times".
- Conflicts use the Drive head revision, not the Drive version. Why: only a content change moves
  the head revision; the version also moves on changes that the server makes itself. Source:
  external: Google Drive API. Enforced by: `NetworkDriveApiTest` "get reads the head revision".
- Two first uploads can both create a file. The oldest file is the backup, and a device that
  created a newer one deletes it. Source: user (spec edge case, two devices at the same time),
  external: Google Drive app data folder. Enforced by: `DefaultDriveBackupRepositoryTest` "a backup
  that another device created first replaces the new one".

### Google access

- Sign-in asks only for the app data folder scope. A sign-in without it is "no access" and keeps no
  token. Source: user (criterion 3, security section of the spec). Enforced by:
  `GoogleOAuthSignInTest` "sign in without the Drive permission is no access and keeps no token".
- Turning sync off never revokes access. Why: a revoke invalidates the tokens of all clients of the
  project, so other devices stop syncing. Source: user (criterion 12), external: Google OAuth.
  Enforced by: none.
- Because access stays, the Android sign-in with no account shows the account picker. Why: without
  it Play services signs in the last account silently. Source: user (ADR 0028), external: Play
  services. Enforced by: `AuthorizationRequestsTest` "aRequestWithNoAccountAsksToPickOne".
- A new sign-in for a known account accepts only that account. Source: user (criterion 16).
  Enforced by: `GoogleOAuthSignInAgainTest` "sign in again with another account is an unknown
  failure and keeps no token".
- The desktop sign-in waits for the browser answer until one deadline. A connection that is not the
  answer of Google does not end the wait. Source: user (spec edge case, five minutes). Enforced by:
  `LoopbackServerTest`.
- A rejected access token is dropped, also from the platform cache, before the one retry. Why: a
  cached rejected token fails each later call. Source: user, external: Play services token cache.
  Enforced by: `NetworkDriveApiTest` "a request with a rejected cached token is sent again with a
  new token", `AndroidGoogleSignInTest`.
- Tokens live only in the secure storage of the platform, never in the database or in logs. Why:
  the tokens give access to the Drive of the user. Source: user (security section of the spec).
  Enforced by: `AccessTokenTest`, `CachedTokenTest`.
- Only a connection failure or a timeout is "no connection". All other failures without their own
  error are "unknown". Why: "no connection" tells the user to check the network, which must be
  true. Source: user (criteria 15, 21). Enforced by: `PlayServicesFailureMapperTest`,
  `NetworkDriveApiTest`.

### Platforms

- iOS accepts the refresh task only with its identifier in the app `Info.plist`, and runs it only
  when the system allows. Source: external: BGTaskScheduler. Enforced by: none.
- Linux desktops without a Secret Service cannot keep the token. Source: external: the keyring
  library. Enforced by: none.

### Scheduling

See ADR 0030.

## Approach

The modules, the network client, the sign-in, the token storage, the backup format, the client ids,
the scheduling and the change times are each one decision below. The code of the sync, Google,
network, storage, work and serialization modules and of the sync feature shows the current shape.

## Left to code

The module and package layout, the error mapping tables beyond the invariants above, the exact
number of conflict tries, the store intents and state, the library coordinates and the
per-platform scheduler setup.

## Assumptions

- The limits of a code (secret, digits, period, counter) are the same for a backup, a stored code
  and an imported code. Why: a code that one path accepts must not be damaged on another. No
  source: criterion 22 names a damaged backup, not limits shared with the other paths.
  Enforced by: `DriveBackupMapperTest`.
- On equal times the backup wins, so the devices converge; an account and a removal of the same
  time keep the account. Why: when in doubt, keep data. No source: no criterion or edge case of the
  spec covers equal times. Enforced by: `SnapshotMergerTest` "the backup wins when both changes
  have the same time".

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

- Device clocks decide the later change; a wrong clock can lose a change.
- Drive has no conditional update, so a write can still land between the revision check and the
  upload. The other device then sees a new revision and sends its change again.
- Real sign-in and Drive calls are not covered by automated tests. They need a manual check with a
  real Google Cloud project.
- The relative time text follows the language of the system, not of the app.
