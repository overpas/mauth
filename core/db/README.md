# core:db

Holds the stored one-time-password entries: the SQLite schema, the per-target driver, the store that
reads and writes entries, and the mapping between a stored row and the domain type. A row that names a type or algorithm this version does not recognise is excluded on read
rather than allowed to fail the whole store.

Secrets are held here unencrypted at rest on all three targets, which is tracked debt rather than an
accepted design.

It also tells whether an entry with a given secret is already stored, so a feature can refuse a duplicate.
