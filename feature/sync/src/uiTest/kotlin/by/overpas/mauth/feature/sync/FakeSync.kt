package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.overview.SyncOverview
import by.overpas.mauth.core.sync.overview.SyncOverviewReader
import by.overpas.mauth.core.sync.status.SyncStatus
import kotlin.time.Instant

class FakeSync(
    account: GoogleAccount? = null,
    status: SyncStatus = SyncStatus(lastSync = null, error = null),
    readAt: Instant = Instant.fromEpochSeconds(NOW_SECONDS),
) : SyncSwitch,
    SyncOverviewReader {

    var overview = SyncOverview(account = account, status = status, readAt = readAt)

    var turnOffCount = 0
        private set

    override suspend fun isOn(): Boolean =
        overview.account != null

    override suspend fun turnOn(account: GoogleAccount) {
        overview = overview.copy(
            account = account,
            status = SyncStatus(
                lastSync = overview.status.lastSync.takeIf { overview.account == account },
                error = null,
            ),
        )
    }

    override suspend fun turnOff(reason: SyncError?) {
        turnOffCount++
        overview = overview.copy(
            account = null,
            status = SyncStatus(lastSync = null, error = reason),
        )
    }

    override suspend fun read(): SyncOverview =
        overview

    companion object {

        const val NOW_SECONDS = 1_800_000_000L
    }
}
