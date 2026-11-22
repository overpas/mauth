package by.overpas.mauth.core.sync.error

import by.overpas.mauth.core.google.GoogleException

internal fun Throwable.toSyncError(): SyncError =
    when (this) {
        is SyncFailure -> error
        is GoogleException.NoAccess -> SyncError.NoAccess
        is GoogleException.StorageFull -> SyncError.StorageFull
        else -> SyncError.NoConnection
    }
