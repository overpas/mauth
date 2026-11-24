package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.feature.sync.settings.SignInFailure
import by.overpas.mauth.feature.sync.settings.SyncSettingsStore

internal fun SyncSettingsStore.State.toGoogleDriveSyncState(): GoogleDriveSyncState {
    val account = overview?.account
    val status = overview?.status
    val error = status?.error
    val isOn = account != null
    return GoogleDriveSyncState(
        isOn = isOn,
        email = account?.email,
        lastSync = overview?.let { it.status.lastSync?.toLastSync(it.readAt) },
        notice = when {
            isOn -> null
            signInFailure == SignInFailure.AccessNotGiven -> SyncNotice.AccessNotGiven
            signInFailure == SignInFailure.Unknown -> SyncNotice.SignInFailed
            error == SyncError.BackupDeleted -> SyncNotice.BackupDeleted
            else -> null
        },
        problem = if (isOn) error?.toProblem() else null,
        turnOffStep = turnOffStep,
        isDeleting = isDeleting,
        isDeletionFailed = isDeletionFailed,
        signInRequest = signInRequest,
    )
}

private fun SyncError.toProblem(): SyncProblem? =
    when (this) {
        SyncError.NoConnection -> SyncProblem.NoConnection
        SyncError.NoAccess -> SyncProblem.NoAccess
        SyncError.StorageFull -> SyncProblem.StorageFull
        SyncError.NewerVersion -> SyncProblem.NewerVersion
        SyncError.BackupDamaged -> SyncProblem.BackupDamaged
        SyncError.Conflict -> SyncProblem.Failed
        SyncError.Unknown -> SyncProblem.Failed
        SyncError.BackupDeleted -> null
    }
