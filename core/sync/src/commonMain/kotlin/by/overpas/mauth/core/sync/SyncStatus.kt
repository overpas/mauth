package by.overpas.mauth.core.sync

import kotlin.time.Instant

data class SyncStatus(
    val lastSync: Instant?,
    val error: SyncError?,
)
