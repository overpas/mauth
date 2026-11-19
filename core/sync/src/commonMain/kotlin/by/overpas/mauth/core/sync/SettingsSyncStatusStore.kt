package by.overpas.mauth.core.sync

import com.russhwolf.settings.Settings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlin.time.Instant

private const val LAST_SYNC_KEY = "sync_last_sync_millis"
private const val ERROR_KEY = "sync_error"

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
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
