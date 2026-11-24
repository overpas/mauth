package by.overpas.mauth.feature.sync.settings

import by.overpas.mauth.core.sync.overview.SyncOverviewReader
import dev.zacsweers.metro.Inject
import kotlin.time.Instant

@Inject
internal class GoogleDriveSyncOverviewLoader(
    private val syncOverviewReader: SyncOverviewReader,
    private val lastSyncMapper: LastSyncMapper,
    private val currentTime: () -> Instant,
) {

    suspend fun load(): GoogleDriveSyncOverview {
        val overview = syncOverviewReader.read()
        return GoogleDriveSyncOverview(
            account = overview.account,
            lastSync = overview.status.lastSync
                ?.let { time -> lastSyncMapper.map(time, currentTime()) },
            error = overview.status.error,
        )
    }
}
