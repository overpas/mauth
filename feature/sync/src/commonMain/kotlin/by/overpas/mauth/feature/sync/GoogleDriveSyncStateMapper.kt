package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.sync.SyncError
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore

internal fun SyncToggleStore.State.toGoogleDriveSyncState(): GoogleDriveSyncState {
    val isOn = email != null
    val error = status.error
    return GoogleDriveSyncState(
        isOn = isOn,
        email = email,
        lastSync = lastSync,
        alert = when {
            isOn -> error?.toMessage()
            isAccessRefused -> SyncAlert.AccessNotGiven
            error == SyncError.CopyDeleted -> SyncAlert.CopyDeleted
            else -> null
        },
        sheet = sheet,
        isDeleting = isDeleting,
        signInRequest = signInRequest,
    )
}

private fun SyncError.toMessage(): SyncAlert? =
    when (this) {
        SyncError.NoConnection -> SyncAlert.NoConnection
        SyncError.NoAccess -> SyncAlert.NoAccess
        SyncError.StorageFull -> SyncAlert.StorageFull
        SyncError.NewerVersion -> SyncAlert.NewerVersion
        SyncError.CopyDeleted -> null
    }
