# core:sync

Holds the copy of the accounts that lives in the user's cloud storage, the rule that merges it with
the accounts of the device, and the run that does a sync. It also keeps the status of the sync: the
time of the last good sync and the last error. The sync is a background work that is on while an
account is signed in. A failed run never changes the accounts of the device.
