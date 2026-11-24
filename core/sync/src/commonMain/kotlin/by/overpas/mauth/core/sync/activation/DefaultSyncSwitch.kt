package by.overpas.mauth.core.sync.activation

import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.google.account.GoogleAccountStore
import by.overpas.mauth.core.google.signin.GoogleSession
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.status.SyncStatusStore
import by.overpas.mauth.core.sync.work.SYNC_WORK_ID
import by.overpas.mauth.core.work.WorkScheduler
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@Inject
@SingleIn(AppScope::class)
internal class DefaultSyncSwitch(
    private val googleAccountStore: GoogleAccountStore,
    private val googleSession: GoogleSession,
    private val syncStatusStore: SyncStatusStore,
    workScheduler: Lazy<WorkScheduler>,
) : SyncSwitch {

    private val workScheduler: WorkScheduler by workScheduler

    override suspend fun isOn(): Boolean =
        googleAccountStore.read() != null

    override suspend fun turnOn(account: GoogleAccount) {
        if (googleAccountStore.read() == account) {
            syncStatusStore.clearError()
        } else {
            syncStatusStore.clear()
        }
        googleAccountStore.save(account)
        workScheduler.schedulePeriodic(SYNC_WORK_ID)
    }

    override suspend fun turnOff(reason: SyncError?) {
        googleAccountStore.read()?.let { account -> googleSession.end(account) }
        googleAccountStore.clear()
        syncStatusStore.clear()
        reason?.let { error -> syncStatusStore.recordError(error) }
        workScheduler.cancel(SYNC_WORK_ID)
    }
}
