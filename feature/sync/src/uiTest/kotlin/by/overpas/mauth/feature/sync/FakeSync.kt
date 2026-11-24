package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.overview.SyncOverview
import by.overpas.mauth.core.sync.overview.SyncOverviewReader
import by.overpas.mauth.core.sync.status.SyncStatus

class FakeSync(
    account: GoogleAccount? = null,
    status: SyncStatus = SyncStatus(lastSync = null, error = null),
) : SyncSwitch,
    SyncOverviewReader {

    var overview = SyncOverview(account = account, status = status)

    var turnOffCount = 0
        private set

    override suspend fun isOn(): Boolean =
        overview.account != null

    override suspend fun turnOn(account: GoogleAccount) {
        overview = SyncOverview(
            account = account,
            status = SyncStatus(
                lastSync = overview.status.lastSync.takeIf { overview.account == account },
                error = null,
            ),
        )
    }

    override suspend fun turnOff(reason: SyncError?) {
        turnOffCount++
        overview = SyncOverview(
            account = null,
            status = SyncStatus(lastSync = null, error = reason),
        )
    }

    override suspend fun read(): SyncOverview =
        overview
}
