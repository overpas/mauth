# core:db

Holds the stored one-time-password entries: the SQLite schema, the per-target driver, the store that
reads and writes entries, and the mapping between a stored row and the domain type `core:otp`
defines. A row that names a type or algorithm this version does not recognise is excluded on read
rather than allowed to fail the whole store.

It is called by `feature:otp` and `feature:add:manual`. Secrets are held here unencrypted at rest on
all three targets, which is tracked debt rather than an accepted design.
