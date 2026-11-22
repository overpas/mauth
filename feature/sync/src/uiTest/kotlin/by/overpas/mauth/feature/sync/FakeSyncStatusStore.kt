package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.status.SyncStatus
import by.overpas.mauth.core.sync.status.SyncStatusStore
import kotlin.time.Instant

class FakeSyncStatusStore(var current: SyncStatus = SyncStatus(lastSync = null, error = null)) :
    SyncStatusStore {

    override suspend fun read(): SyncStatus =
        current

    override suspend fun recordSuccess(time: Instant) {
        current = SyncStatus(lastSync = time, error = null)
    }

    override suspend fun recordError(error: SyncError) {
        current = current.copy(error = error)
    }

    override suspend fun clear() {
        current = SyncStatus(lastSync = null, error = null)
    }
}
