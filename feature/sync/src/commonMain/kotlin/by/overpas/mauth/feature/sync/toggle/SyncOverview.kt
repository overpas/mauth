package by.overpas.mauth.feature.sync.toggle

import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.feature.sync.LastSync

internal data class SyncOverview(
    val email: String?,
    val status: SyncStatus,
    val lastSync: LastSync?,
)
