package by.overpas.mauth.core.sync.activation

import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.google.GoogleSignIn
import by.overpas.mauth.core.sync.run.SYNC_WORK_ID
import by.overpas.mauth.core.sync.status.SyncStatusStore
import by.overpas.mauth.core.work.WorkScheduler

internal class DefaultSyncSwitch(
    private val accountStore: GoogleAccountStore,
    private val signIn: GoogleSignIn,
    private val statusStore: SyncStatusStore,
    scheduler: Lazy<WorkScheduler>,
) : SyncSwitch {

    private val workScheduler: WorkScheduler by scheduler

    override suspend fun isOn(): Boolean =
        accountStore.email() != null

    override suspend fun turnOn(email: String) {
        statusStore.clear()
        accountStore.save(email)
        workScheduler.schedulePeriodic(SYNC_WORK_ID)
    }

    override suspend fun turnOff() {
        signIn.clear()
        accountStore.clear()
        statusStore.clear()
        workScheduler.cancel(SYNC_WORK_ID)
    }
}
