package by.overpas.mauth.core.sync.status

import by.overpas.mauth.core.sync.error.SyncError
import kotlin.time.Instant

internal interface SyncStatusStore {

    suspend fun read(): SyncStatus

    suspend fun recordSuccess(time: Instant)

    suspend fun recordError(error: SyncError)

    suspend fun clearError()

    suspend fun clear()
}
