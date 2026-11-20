package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.sync.SyncStatusStore
import by.overpas.mauth.core.sync.SyncSwitch
import kotlinx.coroutines.flow.first

class FakeSyncSwitch(
    private val accountStore: GoogleAccountStore,
    private val statusStore: SyncStatusStore,
) : SyncSwitch {

    var turnOffCount = 0
        private set

    override suspend fun isOn(): Boolean =
        accountStore.email.first() != null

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
