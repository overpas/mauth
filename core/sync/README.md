# core:sync

Holds the backup of the accounts: one file in the user's Google Drive. It also holds the rule that
merges the backup with the accounts of the device, and the run that does a sync. It keeps the status
of the sync: the time of the last good sync and the last error. The sync is a background work that
is on while an account is signed in. A failed run never changes the accounts of the device.

The code has one package per part: the backup in Drive, the merge, the run of a sync, the status,
the errors, the switch that turns sync on and off, and the DI wiring.
