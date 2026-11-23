package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.core.sync.status.SyncStatusStore
import kotlin.time.Instant

class FakeSyncStatusStore(var syncStatus: SyncStatus = SyncStatus(lastSync = null, error = null)) :
    SyncStatusStore {

    override suspend fun read(): SyncStatus =
        syncStatus

    override suspend fun recordSuccess(time: Instant) {
        syncStatus = SyncStatus(lastSync = time, error = null)
    }

    override suspend fun recordError(error: SyncError) {
        syncStatus = syncStatus.copy(error = error)
    }

    override suspend fun clear() {
        syncStatus = SyncStatus(lastSync = null, error = null)
    }
}
