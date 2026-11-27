# 0033. Change timestamps and removal records for sync

- Status: accepted
- Date: 2026-11-19
- Feature: google-drive-sync

## Context

- The merge needs to know when each account changed and which accounts were removed: the later
  change wins, and a removal reaches the other devices. Source: user (criteria 8, 9).
- The user gave the schema change: a change time on each account and a table of removals. Source:
  user (decision board, database migration).
- Desktop created the schema only for a new file, so an existing file did not migrate. Source:
  measured: 2026-11-19.

## Decision

Migration 1 adds `updatedAt INTEGER NOT NULL DEFAULT 0` to `OtpEntry` and the table
`RemovedOtpEntry(id TEXT NOT NULL PRIMARY KEY, removedAt INTEGER NOT NULL)`. Insert and update set
`updatedAt` to the current time, and delete writes the removal in the same transaction. Desktop
opens its file with a driver that knows the schema version, so existing files migrate too.

## Invariants

- The schema is persisted state. A change of it needs a new migration that keeps the rows of each
  earlier version. Why: users keep their database across app versions. Source: user (decision
  board, database migration). Enforced by: `DriverFactoryMigrationTest` "a file of the first version
  without a user version is migrated", "a file of the first version with a user version is
  migrated", "the removal table exists after a migration".
- An account from before the migration gets the change time 0. Why: any change on another device
  then wins over it. Source: user (this decision). Enforced by: `DriverFactoryMigrationTest` "a
  file of the first version without a user version is migrated".
- An insert and an update set the change time to the current time; a change of the use count does
  not. Why: use counts stay on each device, so they must not make an account look changed. Source:
  user (criterion 10). Enforced by: `SqliteOtpDbTest` "insert sets updated at from the time
  provider", "update sets updated at from the time provider", "usage count increment keeps updated
  at".
- A delete writes its removal in the same transaction. Why: a lost removal brings the account back
  at the next sync. Source: user (criterion 8). Enforced by: `SqliteOtpDbTest` "delete records the
  removal in the same transaction".

## Left to code

The query names, the way each platform driver reads the schema version, and the way the merge reads
the times: a snapshot at each run needs no change flow from the database.

## Alternatives

- A separate sync log table: more writes and a second source of truth.

## Consequences

- Accounts from before the migration have the change time 0, so any change elsewhere wins over them.
- The merge is last-writer-wins per account id, by the device clocks.
