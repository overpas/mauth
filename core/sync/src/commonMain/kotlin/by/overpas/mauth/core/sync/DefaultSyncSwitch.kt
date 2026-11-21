package by.overpas.mauth.core.sync

import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.google.GoogleSignIn
import by.overpas.mauth.core.work.WorkScheduler

internal class DefaultSyncSwitch(
    private val accountStore: GoogleAccountStore,
    private val signIn: GoogleSignIn,
    private val statusStore: SyncStatusStore,
    private val scheduler: Lazy<WorkScheduler>,
) : SyncSwitch {

    override suspend fun isOn(): Boolean =
        accountStore.email() != null

    override suspend fun turnOn(email: String) {
        statusStore.clear()
        accountStore.save(email)
        scheduler.value.submit(SYNC_WORK_ID)
    }

    override suspend fun turnOff() {
        signIn.clear()
        accountStore.clear()
        statusStore.clear()
        scheduler.value.cancel(SYNC_WORK_ID)
    }
}
