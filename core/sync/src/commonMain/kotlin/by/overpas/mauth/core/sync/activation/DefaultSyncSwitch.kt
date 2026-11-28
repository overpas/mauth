package by.overpas.mauth.core.sync.activation

import by.overpas.mauth.core.db.sync.OtpSyncDb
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
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

@Inject
@SingleIn(AppScope::class)
internal class DefaultSyncSwitch(
    private val googleAccountStore: GoogleAccountStore,
    private val googleSession: GoogleSession,
    private val syncStatusStore: SyncStatusStore,
    private val otpSyncDb: OtpSyncDb,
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
            otpSyncDb.forgetRemovals()
        }
        googleAccountStore.save(account)
        workScheduler.schedulePeriodic(SYNC_WORK_ID)
    }

    override suspend fun turnOff(reason: SyncError?) {
        withContext(NonCancellable) {
            googleSession.end()
            googleAccountStore.clear()
            syncStatusStore.clear()
            reason?.let { error -> syncStatusStore.recordError(error) }
            workScheduler.cancel(SYNC_WORK_ID)
        }
    }
}
