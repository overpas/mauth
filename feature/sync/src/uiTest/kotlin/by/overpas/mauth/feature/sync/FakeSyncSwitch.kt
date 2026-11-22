package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.sync.activation.SyncSwitch
import by.overpas.mauth.core.sync.status.SyncStatusStore

class FakeSyncSwitch(
    private val googleAccountStore: GoogleAccountStore,
    private val syncStatusStore: SyncStatusStore,
) : SyncSwitch {

    var turnOffCount = 0
        private set

    override suspend fun isOn(): Boolean =
        googleAccountStore.email() != null

    override suspend fun turnOn(email: String) {
        syncStatusStore.clear()
        googleAccountStore.save(email)
    }

    override suspend fun turnOff() {
        turnOffCount++
        googleAccountStore.clear()
        syncStatusStore.clear()
    }
}
