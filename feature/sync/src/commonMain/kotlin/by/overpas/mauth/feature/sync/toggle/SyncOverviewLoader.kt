package by.overpas.mauth.feature.sync.toggle

import by.overpas.mauth.core.google.account.GoogleAccountStore
import by.overpas.mauth.core.sync.status.SyncStatusStore
import dev.zacsweers.metro.Inject
import kotlin.time.Instant

@Inject
internal class SyncOverviewLoader(
    private val googleAccountStore: GoogleAccountStore,
    private val syncStatusStore: SyncStatusStore,
    private val lastSyncMapper: LastSyncMapper,
    private val currentTime: () -> Instant,
) {

    suspend fun load(): SyncOverview {
        val status = syncStatusStore.read()
        return SyncOverview(
            account = googleAccountStore.read(),
            status = status,
            lastSync = status.lastSync?.let { time -> lastSyncMapper.map(time, currentTime()) },
        )
    }
}
