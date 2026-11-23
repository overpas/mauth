# core:db

Holds the storage of the accounts and its mapping to the domain types. A stored row that this
version cannot read is excluded on read, so it does not make the whole store fail. A database file
of an earlier version is migrated when it opens.

Each account keeps the time of its last change, and a removed account leaves a removal record, so
that a sync can merge accounts between devices. Bookkeeping that the user does not edit, such as the
use count, does not change that time.
