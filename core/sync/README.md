# core:sync

Holds the sync of the accounts with a backup in the cloud storage of the user, the rule that merges
the backup with the accounts of the device, and the status of the sync. The sync is background work
that is on while an account is signed in. A failed run never changes the accounts of the device.
