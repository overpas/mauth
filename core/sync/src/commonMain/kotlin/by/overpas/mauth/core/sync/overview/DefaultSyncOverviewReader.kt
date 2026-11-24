package by.overpas.mauth.core.sync.overview

import by.overpas.mauth.core.google.account.GoogleAccountStore
import by.overpas.mauth.core.sync.status.SyncStatusStore
import dev.zacsweers.metro.Inject

@Inject
internal class DefaultSyncOverviewReader(
    private val googleAccountStore: GoogleAccountStore,
    private val syncStatusStore: SyncStatusStore,
) : SyncOverviewReader {

    override suspend fun read(): SyncOverview =
        SyncOverview(
            account = googleAccountStore.read(),
            status = syncStatusStore.read(),
        )
}
