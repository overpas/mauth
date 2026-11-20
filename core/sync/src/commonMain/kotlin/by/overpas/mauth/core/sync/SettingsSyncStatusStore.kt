package by.overpas.mauth.core.sync

import com.russhwolf.settings.Settings
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withContext
import kotlin.time.Instant

private const val LAST_SYNC_KEY = "sync_last_sync_millis"
private const val ERROR_KEY = "sync_error"

internal class SettingsSyncStatusStore(
    private val settings: Lazy<Settings>,
    private val ioDispatcher: CoroutineDispatcher,
) : SyncStatusStore {

    private val saved = MutableStateFlow<SyncStatus?>(null)

    override val status: Flow<SyncStatus> =
        saved
            .onStart { current() }
            .filterNotNull()
            .distinctUntilChanged()

    override suspend fun recordSuccess(time: Instant) {
        withContext(ioDispatcher) {
            settings.value.putLong(LAST_SYNC_KEY, time.toEpochMilliseconds())
            settings.value.remove(ERROR_KEY)
        }
        saved.value = SyncStatus(lastSync = time, error = null)
    }

    override suspend fun recordError(error: SyncError) {
        val current = current()
        withContext(ioDispatcher) { settings.value.putString(ERROR_KEY, error.name) }
        saved.value = current.copy(error = error)
    }

    override suspend fun clear() {
        withContext(ioDispatcher) {
            settings.value.remove(LAST_SYNC_KEY)
            settings.value.remove(ERROR_KEY)
        }
        saved.value = SyncStatus(lastSync = null, error = null)
    }

    private suspend fun current(): SyncStatus =
        saved.value ?: read().let { status ->
            if (saved.compareAndSet(null, status)) status else checkNotNull(saved.value)
        }

    private suspend fun read(): SyncStatus =
        withContext(ioDispatcher) {
            SyncStatus(
                lastSync = settings.value.getLongOrNull(LAST_SYNC_KEY)
                    ?.let(Instant::fromEpochMilliseconds),
                error = settings.value.getStringOrNull(ERROR_KEY)
                    ?.let { name -> SyncError.entries.firstOrNull { it.name == name } },
            )
        }
}
