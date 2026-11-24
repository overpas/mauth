package by.overpas.mauth.feature.sync

data class GoogleDriveSyncState(
    val isOn: Boolean = false,
    val email: String? = null,
    val lastSync: LastSync? = null,
    val notice: SyncNotice? = null,
    val error: SyncErrorMessage? = null,
    val turnOffStep: TurnOffStep? = null,
    val isDeleting: Boolean = false,
    val isDeletionFailed: Boolean = false,
    val signInRequest: SignInRequest? = null,
)
