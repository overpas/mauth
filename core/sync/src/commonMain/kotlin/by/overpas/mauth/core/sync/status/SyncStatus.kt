package by.overpas.mauth.core.sync.status

import by.overpas.mauth.core.sync.error.SyncError
import kotlin.time.Instant

data class SyncStatus(
    val lastSync: Instant?,
    val error: SyncError?,
)
