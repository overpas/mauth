package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.feature.sync.settings.SignInFailure
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore

internal fun SyncSettingsStore.State.toGoogleDriveSyncState(): GoogleDriveSyncState {
    val isOn = account != null
    return GoogleDriveSyncState(
        isOn = isOn,
        email = account?.email,
        lastSync = lastSync,
        notice = when {
            isOn -> null
            signInFailure == SignInFailure.AccessNotGiven -> SyncNotice.AccessNotGiven
            signInFailure == SignInFailure.Unknown -> SyncNotice.SignInFailed
            error == SyncError.BackupDeleted -> SyncNotice.BackupDeleted
            else -> null
        },
        error = if (isOn) error?.toMessage() else null,
        turnOffStep = turnOffStep,
        isDeleting = isDeleting,
        isDeletionFailed = isDeletionFailed,
        signInRequest = signInRequest,
    )
}

private fun SyncError.toMessage(): SyncErrorMessage? =
    when (this) {
        SyncError.NoConnection -> SyncErrorMessage.NoConnection
        SyncError.NoAccess -> SyncErrorMessage.NoAccess
        SyncError.StorageFull -> SyncErrorMessage.StorageFull
        SyncError.NewerVersion -> SyncErrorMessage.NewerVersion
        SyncError.BackupDamaged -> SyncErrorMessage.BackupDamaged
        SyncError.Conflict -> SyncErrorMessage.Failed
        SyncError.Unknown -> SyncErrorMessage.Failed
        SyncError.BackupDeleted -> null
    }
