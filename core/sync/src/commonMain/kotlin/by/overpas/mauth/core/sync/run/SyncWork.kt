package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.work.BackgroundWork

internal const val SYNC_WORK_ID = "by.overpas.mauth.sync"

internal class SyncWork(
    private val accountStore: GoogleAccountStore,
    private val syncRun: SyncRun,
) : BackgroundWork {

    override val id: String = SYNC_WORK_ID

    override suspend fun isEnabled(): Boolean =
        accountStore.email() != null

    override suspend fun run(): Result<Unit> =
        syncRun.run()
}
