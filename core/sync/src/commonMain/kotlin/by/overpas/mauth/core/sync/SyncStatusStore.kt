package by.overpas.mauth.core.sync

import kotlin.time.Instant

interface SyncStatusStore {

    suspend fun read(): SyncStatus

    suspend fun recordSuccess(time: Instant)

    suspend fun recordError(error: SyncError)

    suspend fun clear()
}
