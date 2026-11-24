package by.overpas.mauth.feature.sync.toggle

import by.overpas.mauth.core.google.account.GoogleAccountStore
import by.overpas.mauth.core.sync.status.SyncStatusStore
import by.overpas.mauth.feature.sync.FakeGoogleAccountStore
import by.overpas.mauth.feature.sync.FakeSyncStatusStore
import kotlin.time.Instant

internal fun syncOverviewLoader(
    googleAccountStore: GoogleAccountStore = FakeGoogleAccountStore(),
    syncStatusStore: SyncStatusStore = FakeSyncStatusStore(),
    now: Instant = Instant.fromEpochSeconds(1_800_000_000L),
): SyncOverviewLoader =
    SyncOverviewLoader(
        googleAccountStore = googleAccountStore,
        syncStatusStore = syncStatusStore,
        lastSyncMapper = LastSyncMapper(),
        currentTime = { now },
    )
