package by.overpas.mauth.feature.sync.toggle

import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.sync.status.SyncStatusStore
import dev.zacsweers.metro.Inject
import kotlin.time.Instant

@Inject
internal class SyncOverviewLoader(
    private val accountStore: GoogleAccountStore,
    private val statusStore: SyncStatusStore,
    private val lastSyncMapper: LastSyncMapper,
    private val currentTime: () -> Instant,
) {

    suspend fun load(): SyncOverview {
        val status = statusStore.read()
        return SyncOverview(
            email = accountStore.email(),
            status = status,
            lastSync = status.lastSync?.let { time -> lastSyncMapper.map(time, currentTime()) },
        )
    }
}
