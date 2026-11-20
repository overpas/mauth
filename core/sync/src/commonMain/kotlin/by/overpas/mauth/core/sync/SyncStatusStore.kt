package by.overpas.mauth.core.sync

import kotlinx.coroutines.flow.Flow
import kotlin.time.Instant

interface SyncStatusStore {

    val status: Flow<SyncStatus>

    suspend fun recordSuccess(time: Instant)

    suspend fun recordError(error: SyncError)

    suspend fun clear()
}
