package by.overpas.mauth.core.sync

import com.russhwolf.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Instant

private const val LAST_SYNC_KEY = "sync_last_sync_millis"
private const val ERROR_KEY = "sync_error"

internal class SettingsSyncStatusStore(private val settings: Settings) : SyncStatusStore {

    override val status: StateFlow<SyncStatus>
        field = MutableStateFlow(read())

    override fun recordSuccess(time: Instant) {
        settings.putLong(LAST_SYNC_KEY, time.toEpochMilliseconds())
        settings.remove(ERROR_KEY)
        status.value = SyncStatus(lastSync = time, error = null)
    }

    override fun recordError(error: SyncError) {
        settings.putString(ERROR_KEY, error.name)
        status.value = status.value.copy(error = error)
    }

    override fun clear() {
        settings.remove(LAST_SYNC_KEY)
        settings.remove(ERROR_KEY)
        status.value = SyncStatus(lastSync = null, error = null)
    }

    private fun read(): SyncStatus =
        SyncStatus(
            lastSync = settings.getLongOrNull(LAST_SYNC_KEY)?.let(Instant::fromEpochMilliseconds),
            error = settings.getStringOrNull(ERROR_KEY)
                ?.let { name -> SyncError.entries.firstOrNull { it.name == name } },
        )
}
