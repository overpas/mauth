package by.overpas.mauth.core.sync

import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Instant

interface SyncStatusStore {

    val status: StateFlow<SyncStatus>

    fun recordSuccess(time: Instant)

    fun recordError(error: SyncError)

    fun clear()
}
