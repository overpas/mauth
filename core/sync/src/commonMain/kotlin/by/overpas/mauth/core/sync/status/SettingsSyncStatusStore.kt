package by.overpas.mauth.core.sync.status

import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.sync.error.SyncError
import com.russhwolf.settings.Settings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import kotlin.time.Instant

private const val LAST_SYNC_KEY = "sync_last_sync_millis"
private const val ERROR_KEY = "sync_error"

@Inject
@SingleIn(AppScope::class)
internal class SettingsSyncStatusStore(
    settings: Lazy<Settings>,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
) : SyncStatusStore {

    private val settings: Settings by settings

    override suspend fun read(): SyncStatus =
        withContext(ioDispatcher) {
            SyncStatus(
                lastSync = settings.getLongOrNull(LAST_SYNC_KEY)
                    ?.let(Instant::fromEpochMilliseconds),
                error = settings.getStringOrNull(ERROR_KEY)
                    ?.let { name -> SyncError.entries.firstOrNull { it.name == name } },
            )
        }

    override suspend fun recordSuccess(time: Instant) {
        withContext(ioDispatcher) {
            settings.putLong(LAST_SYNC_KEY, time.toEpochMilliseconds())
            settings.remove(ERROR_KEY)
        }
    }

    override suspend fun recordError(error: SyncError) {
        withContext(ioDispatcher) { settings.putString(ERROR_KEY, error.name) }
    }

    override suspend fun clearError() {
        withContext(ioDispatcher) { settings.remove(ERROR_KEY) }
    }

    override suspend fun clear() {
        withContext(ioDispatcher) {
            settings.remove(LAST_SYNC_KEY)
            settings.remove(ERROR_KEY)
        }
    }
}
