package by.overpas.mauth.core.sync.error

import by.overpas.mauth.core.google.error.GoogleException

internal fun Throwable.toSyncError(): SyncError =
    when (this) {
        is SyncException -> error
        is GoogleException.NoAccess -> SyncError.NoAccess
        is GoogleException.StorageFull -> SyncError.StorageFull
        is GoogleException.NoConnection -> SyncError.NoConnection
        else -> SyncError.Unknown
    }
