package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore

internal fun SyncToggleStore.State.toGoogleDriveSyncState(): GoogleDriveSyncState {
    val isOn = account != null
    val error = status.error
    return GoogleDriveSyncState(
        isOn = isOn,
        email = account?.email,
        lastSync = lastSync,
        alert = when {
            isOn -> error?.toAlert()
            isAccessRefused -> SyncAlert.AccessNotGiven
            error == SyncError.BackupDeleted -> SyncAlert.BackupDeleted
            else -> null
        },
        sheet = sheet,
        isDeleting = isDeleting,
        isDeletionFailed = isDeletionFailed,
        signInRequest = signInRequest,
    )
}

private fun SyncError.toAlert(): SyncAlert? =
    when (this) {
        SyncError.NoConnection -> SyncAlert.NoConnection
        SyncError.NoAccess -> SyncAlert.NoAccess
        SyncError.StorageFull -> SyncAlert.StorageFull
        SyncError.NewerVersion -> SyncAlert.NewerVersion
        SyncError.Conflict -> SyncAlert.Failed
        SyncError.Unknown -> SyncAlert.Failed
        SyncError.BackupDeleted -> null
    }
