package by.overpas.mauth.feature.sync.settings

import by.overpas.mauth.core.sync.overview.SyncOverviewReader
import by.overpas.mauth.feature.sync.FakeSync
import kotlin.time.Instant

internal fun googleDriveSyncOverviewLoader(
    syncOverviewReader: SyncOverviewReader = FakeSync(),
    now: Instant = Instant.fromEpochSeconds(1_800_000_000L),
): GoogleDriveSyncOverviewLoader =
    GoogleDriveSyncOverviewLoader(
        syncOverviewReader = syncOverviewReader,
        lastSyncMapper = LastSyncMapper(),
        currentTime = { now },
    )
