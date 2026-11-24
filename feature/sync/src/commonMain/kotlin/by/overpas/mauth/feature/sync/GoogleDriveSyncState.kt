package by.overpas.mauth.feature.sync

data class GoogleDriveSyncState(
    val isOn: Boolean = false,
    val email: String? = null,
    val lastSync: LastSync? = null,
    val alert: SyncAlert? = null,
    val sheet: SyncSheet? = null,
    val isDeleting: Boolean = false,
    val isDeletionFailed: Boolean = false,
    val signInRequest: SignInRequest? = null,
)
