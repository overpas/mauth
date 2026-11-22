package by.overpas.mauth.feature.sync.toggle

import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.sync.status.SyncStatusStore
import by.overpas.mauth.feature.sync.FakeGoogleAccountStore
import by.overpas.mauth.feature.sync.FakeSyncStatusStore
import kotlin.time.Instant

internal fun syncOverviewLoader(
    accountStore: GoogleAccountStore = FakeGoogleAccountStore(),
    statusStore: SyncStatusStore = FakeSyncStatusStore(),
    now: Instant = Instant.fromEpochSeconds(1_800_000_000L),
): SyncOverviewLoader =
    SyncOverviewLoader(
        accountStore = accountStore,
        statusStore = statusStore,
        lastSyncMapper = LastSyncMapper(),
        currentTime = { now },
    )
