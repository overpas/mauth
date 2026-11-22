package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.status.SyncStatusStore

class FakeSyncSwitch(
    private val accountStore: GoogleAccountStore,
    private val statusStore: SyncStatusStore,
) : SyncSwitch {

    var turnOffCount = 0
        private set

    override suspend fun isOn(): Boolean =
        accountStore.email() != null

    override suspend fun turnOn(email: String) {
        statusStore.clear()
        accountStore.save(email)
    }

    override suspend fun turnOff() {
        turnOffCount++
        accountStore.clear()
        statusStore.clear()
    }
}
