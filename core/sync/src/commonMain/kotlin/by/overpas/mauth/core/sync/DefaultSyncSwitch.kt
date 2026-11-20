package by.overpas.mauth.core.sync

import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.google.GoogleSignIn
import kotlinx.coroutines.flow.first

internal class DefaultSyncSwitch(
    private val accountStore: GoogleAccountStore,
    private val signIn: GoogleSignIn,
    private val statusStore: SyncStatusStore,
) : SyncSwitch {

    override suspend fun isOn(): Boolean =
        accountStore.email.first() != null

    override suspend fun turnOn(email: String) {
        statusStore.clear()
        accountStore.save(email)
    }

    override suspend fun turnOff() {
        signIn.clear()
        accountStore.clear()
        statusStore.clear()
    }
}
