package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.account.GoogleAccountStore
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.status.SyncStatusStore

class FakeSyncSwitch(
    private val googleAccountStore: GoogleAccountStore,
    private val syncStatusStore: SyncStatusStore,
) : SyncSwitch {

    var turnOffCount = 0
        private set

    override suspend fun isOn(): Boolean =
        googleAccountStore.read() != null

    override suspend fun turnOn(account: GoogleAccount) {
        syncStatusStore.clear()
        googleAccountStore.save(account)
    }

    override suspend fun turnOff(reason: SyncError?) {
        turnOffCount++
        googleAccountStore.clear()
        syncStatusStore.clear()
    }
}
