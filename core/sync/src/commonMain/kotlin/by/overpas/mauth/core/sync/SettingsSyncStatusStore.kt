package by.overpas.mauth.core.sync

import com.russhwolf.settings.Settings
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlin.time.Instant

private const val LAST_SYNC_KEY = "sync_last_sync_millis"
private const val ERROR_KEY = "sync_error"

internal class SettingsSyncStatusStore(
    private val settings: Lazy<Settings>,
    private val ioDispatcher: CoroutineDispatcher,
) : SyncStatusStore {

    override suspend fun read(): SyncStatus =
        withContext(ioDispatcher) {
            SyncStatus(
                lastSync = settings.value.getLongOrNull(LAST_SYNC_KEY)
                    ?.let(Instant::fromEpochMilliseconds),
                error = settings.value.getStringOrNull(ERROR_KEY)
                    ?.let { name -> SyncError.entries.firstOrNull { it.name == name } },
            )
        }

    override suspend fun recordSuccess(time: Instant) {
        withContext(ioDispatcher) {
            settings.value.putLong(LAST_SYNC_KEY, time.toEpochMilliseconds())
            settings.value.remove(ERROR_KEY)
        }
    }

    override suspend fun recordError(error: SyncError) {
        withContext(ioDispatcher) { settings.value.putString(ERROR_KEY, error.name) }
    }

    override suspend fun clear() {
        withContext(ioDispatcher) {
            settings.value.remove(LAST_SYNC_KEY)
            settings.value.remove(ERROR_KEY)
        }
    }
}
