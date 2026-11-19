# core:db

Holds the stored one-time-password entries: the SQLite schema, the per-target driver, the store that
reads and writes entries, and the mapping between a stored row and the domain type. A row that names a type or algorithm this version does not recognise is excluded on read
rather than allowed to fail the whole store.

Secrets are held here unencrypted at rest on all three targets, which is tracked debt rather than an
accepted design.

It also tells whether an entry with a given secret is already stored, so a feature can refuse a duplicate.

Each entry keeps the time of its last change, and a removed entry leaves a removal record, so a
separate read and apply for syncing can merge accounts between devices. The usage count does not
change the time of the last change. A database file of an earlier version is migrated when it opens.
