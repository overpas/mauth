package by.overpas.mauth.core.sync

import dev.zacsweers.metro.Inject

@Inject
internal class SyncFailureHandler(
    private val statusStore: SyncStatusStore,
    private val syncSwitch: SyncSwitch,
) {

    suspend fun handle(failure: Throwable) {
        val error = failure.toSyncError()
        if (error == SyncError.CopyDeleted) {
            syncSwitch.turnOff()
        }
        statusStore.recordError(error)
    }
}
