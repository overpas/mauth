# 0033. Change timestamps and removal records for sync

- Status: accepted
- Date: 2026-11-19
- Feature: google-drive-sync

## Context

The merge needs to know when each account changed and which accounts were removed, without a sync
log table and without a change flow from the database.

## Decision

Migration 1 adds `updatedAt INTEGER NOT NULL DEFAULT 0` to `OtpEntry` and the table
`RemovedOtpEntry(id TEXT NOT NULL PRIMARY KEY, removedAt INTEGER NOT NULL)`. Insert and update set
`updatedAt` to the current time. Delete writes the removal in the same transaction. Desktop opens
its file with the schema-aware JDBC driver, so existing files migrate too.

## Alternatives

- A separate sync log table: more writes and a second source of truth.

## Consequences

- Accounts from before the migration have `updatedAt` 0, so any change elsewhere wins over them.
- The merge is last-writer-wins per account id, by the device clocks.
