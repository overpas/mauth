package by.overpas.mauth.feature.sync.toggle

import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.sync.SyncStatus
import by.overpas.mauth.core.sync.SyncStatusStore
import by.overpas.mauth.feature.sync.toggle.SyncToggleStore.Message
import dev.zacsweers.metro.Inject
import kotlin.time.Instant

@Inject
internal class SyncStateLoader(
    private val accountStore: GoogleAccountStore,
    private val statusStore: SyncStatusStore,
    private val lastSyncMapper: LastSyncMapper,
    private val currentTime: () -> Instant,
) {

    suspend fun load(): List<Message> =
        listOf(
            Message.AccountChanged(accountStore.email()),
            statusChanged(statusStore.read()),
        )

    fun statusChanged(status: SyncStatus): Message.StatusChanged =
        Message.StatusChanged(
            status = status,
            lastSync = status.lastSync?.let { time -> lastSyncMapper.map(time, currentTime()) },
        )
}
