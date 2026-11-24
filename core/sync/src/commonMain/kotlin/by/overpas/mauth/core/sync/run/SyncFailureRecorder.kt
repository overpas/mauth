package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.error.toSyncError
import by.overpas.mauth.core.sync.status.SyncStatusStore
import dev.zacsweers.metro.Inject

@Inject
internal class SyncFailureRecorder(
    private val syncStatusStore: SyncStatusStore,
    private val syncSwitch: SyncSwitch,
) {

    suspend fun record(failure: Throwable) {
        val error = failure.toSyncError()
        if (error == SyncError.BackupDeleted) {
            syncSwitch.turnOff(reason = error)
        } else {
            syncStatusStore.recordError(error)
        }
    }
}
