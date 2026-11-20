package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.sync.SyncError
import by.overpas.mauth.core.sync.SyncStatus
import by.overpas.mauth.core.sync.SyncStatusStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.time.Instant

class FakeSyncStatusStore(initial: SyncStatus = SyncStatus(lastSync = null, error = null)) :
    SyncStatusStore {

    override val status: Flow<SyncStatus>
        field = MutableStateFlow(initial)

    override suspend fun recordSuccess(time: Instant) {
        status.value = SyncStatus(lastSync = time, error = null)
    }

    override suspend fun recordError(error: SyncError) {
        status.value = status.value.copy(error = error)
    }

    override suspend fun clear() {
        status.value = SyncStatus(lastSync = null, error = null)
    }
}
