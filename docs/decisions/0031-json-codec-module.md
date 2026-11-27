# 0031. JSON backup format and a serialization module

- Status: accepted
- Date: 2026-11-19
- Feature: google-drive-sync

## Context

- The backup in Drive outlives app versions, and a version that is older than the backup stops the
  sync. Source: user (criterion 18).
- The backup holds the issuer, the name, the secret, the type, the algorithm, the digits, the
  period, the counter and the note of each account, and no use counts. Source: user (criterion 10).
- Serialization lives in its own module, and modules do not create their own JSON instances, so
  one module sets the JSON rules. Calls without an explicit serializer work as in
  kotlinx.serialization. Source: user (decision board, copy format).

## Decision

The backup is one JSON file, `mauth-sync.json`, in the Drive app data folder, with a format version,
the accounts and the removals. A serialization module hides kotlinx.serialization behind its own
JSON codec contract, with reified extensions for calls without a serializer, over one configured
JSON instance in the app graph.

## Invariants

- The backup is the one file `mauth-sync.json` in the app data folder. Why: each device and each
  app version finds the backup by that name; a new name makes them miss it and create a second
  backup. Source: user (decision board, copy format; business spec, security and privacy).
  Enforced by: none.
- The file holds a format version, the accounts (id, issuer, name, Base32 secret, type, algorithm,
  digits, period, counter, note, change time) and the removals (id, removal time). Why: another app
  version reads the same file. Source: user (criterion 10). Enforced by: `DriveBackupMapperTest` "a
  time based account is copied with its base32 secret", "a counter based account is read back from
  the backup".
- The format version is the top-level key `formatVersion`. A backup of a higher format version
  stops the sync as "newer". Why: each app version reads the key before it reads the rest. Source:
  user (criterion 18). Enforced by: `SyncWorkTest` "a backup of a newer version stops the sync".
- The reader ignores unknown keys. Why: one place sets the JSON rules for all readers. Source: user
  (decision board, copy format). Enforced by: `KotlinxJsonCodecTest` "unknown keys are ignored".
- A decode error is a failure value, not a thrown exception. Why: a damaged backup stops the sync
  and changes nothing. Source: user (decision board, copy format; criterion 22).
  Enforced by: `KotlinxJsonCodecTest` "malformed text gives a failure", "text of another shape gives
  a failure".
- Code outside the serialization module creates no new JSON instance. The saved-state instances
  that came before this feature stay. Why: the JSON rules and the error mapping stay in one place.
  Source: user (decision board, copy format). Enforced by: none.

## Left to code

The names of the codec members, the backup models and the module that applies the serialization
plugin to them.

## Alternatives

- Protobuf: smaller, but not readable and field numbers kept by hand.
- One JSON instance in the graph: callers use kotlinx.serialization directly and wrap its
  exceptions.

## Consequences

- One module sets the JSON rules and maps decode errors to `Result`.
