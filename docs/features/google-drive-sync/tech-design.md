# Google Drive sync: technical design

## Constraints and invariants

The criteria numbers refer to the business spec.

### Data safety

- A backup is read whole or not at all. An unreadable or damaged backup stops the sync and writes
  nothing. Why: an upload after a partial read drops accounts. Source: user (criteria 18, 19, 22).
- A failed run changes nothing on the device. Source: user (criterion 19).
- The first sync of a device keeps each of its accounts, also against a removal in the backup.
  Why: a device that joins must not lose what it had. Source: user (criterion 6).
- A run and the delete-and-turn-off never interleave, so a run cannot upload a deleted backup
  again. Source: user (criterion 13).
- A turn-off that started always ends, also when its caller is cancelled. Why: a half turn-off
  keeps the schedule of a sync that the user stopped.
- The deletion of the backup does not read it, so it works for a damaged backup. Source: user
  (criterion 22).
- Each change of an account and each removal records its time in the same transaction as the
  change. Why: the merge needs both, and a change without its time looks old. A sync that applies a
  merge keeps the given times, so applied changes do not look new. Source: ADR 0033.

### Merge

- Per account, the later change wins; for a counter on both sides, the higher counter wins. Source:
  user (criterion 9).
- On equal times the backup wins, so the devices converge; an account and a removal of the same
  time keep the account. Why: when in doubt, keep data.
- Two accounts with the same secret become one. Source: user (criterion 6).
- Device clocks decide. A wrong clock can lose a change. Source: accepted risk.
- A backup of a newer format, or with an account type or algorithm that this version does not
  know, stops the sync as "newer". Source: user (criterion 18).
- A backup holds no usage counts. Source: user (criterion 10).

### Conflicts

- Another device can write between the download and the upload. The run detects it, merges again
  and gives up after a bounded number of tries with the "conflict" error. A run that gives up is not
  a success, so a first sync stays a first sync. Source: user (criterion 21 and its edge case).
- Conflicts use the Drive head revision, not the Drive version. Why: only a content change moves
  the head revision; the version also moves on changes that the server makes itself. Source:
  external, Google Drive API.
- Drive has no conditional update, so a write can still land between the check and the upload.
  The other device then sees a new revision and sends its change again. Source: external, Google
  Drive API.
- Two first uploads can both create a file. The oldest file is the backup. Source: external,
  Google Drive app data folder.

### Google access

- Sign-in asks only for the app data folder scope. A sign-in without it is "no access" and keeps no
  token. Source: user (criterion 3), security section of the spec.
- Turning sync off never revokes access. Why: a revoke invalidates the tokens of all clients of the
  project, so other devices stop syncing. Source: user (criterion 12), external, Google OAuth.
- Because access stays, the Android sign-in must show the account picker. Without it Play services
  signs in the last account silently. Source: external, Play services.
- A new sign-in for a known account accepts only that account. Source: user (criterion 16).
- The desktop sign-in has one deadline for the browser answer. A connection that is not the
  answer of Google does not end the wait. Source: user (spec edge case, five minutes).
- Tokens live only in the secure storage of the platform, never in the database or in logs. Source:
  user (security section).
- A rejected access token is dropped, also from the platform cache, before the one retry. Why: a
  cached rejected token fails each later call.
- Only a connection failure or a timeout is "no connection". All other failures without their own
  error are "unknown". Why: "no connection" tells the user to check the network, which must be
  true. Source: user (criteria 15, 21).

### Scheduling

See ADR 0030. Storage is never read on the main thread; the first sync after turn-on outlives the
screen.

### Platforms

- Linux desktops without a Secret Service cannot keep the token. Source: external, the keyring
  library.
- iOS runs the daily task only when the system allows. Source: external, BGTaskScheduler.

## Approach

The modules, the network client, the sign-in, the token storage, the backup format, the client ids,
the scheduling and the change times are each one decision below. The code of the sync, Google,
network, storage, work and serialization modules and of the sync feature shows the current shape.

## Left to code

The module and package layout, the error mapping tables, the exact number of conflict tries, the
store intents and state, the library coordinates, the backup field list beyond the criteria, and
the per-platform scheduler setup.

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

- Real sign-in and Drive calls are not covered by automated tests. They need a manual check with a
  real Google Cloud project.
- The relative time text follows the language of the system, not of the app.
