package by.overpas.mauth.core.sync.activation

import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.google.GoogleSignIn
import by.overpas.mauth.core.sync.run.SYNC_WORK_ID
import by.overpas.mauth.core.sync.status.SyncStatusStore
import by.overpas.mauth.core.work.WorkScheduler
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@Inject
@SingleIn(AppScope::class)
internal class DefaultSyncSwitch(
    private val googleAccountStore: GoogleAccountStore,
    private val googleSignIn: GoogleSignIn,
    private val syncStatusStore: SyncStatusStore,
    workScheduler: Lazy<WorkScheduler>,
) : SyncSwitch {

    private val workScheduler: WorkScheduler by workScheduler

    override suspend fun isOn(): Boolean =
        googleAccountStore.email() != null

    override suspend fun turnOn(email: String) {
        syncStatusStore.clear()
        googleAccountStore.save(email)
        workScheduler.schedulePeriodic(SYNC_WORK_ID)
    }

    override suspend fun turnOff() {
        googleSignIn.clear()
        googleAccountStore.clear()
        syncStatusStore.clear()
        workScheduler.cancel(SYNC_WORK_ID)
    }
}
