package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.work.BackgroundWork

internal const val SYNC_WORK_ID = "by.overpas.mauth.sync"

internal class SyncWork(
    private val googleAccountStore: GoogleAccountStore,
    private val syncRunner: SyncRunner,
) : BackgroundWork {

    override val id: String = SYNC_WORK_ID

    override suspend fun isEnabled(): Boolean =
        googleAccountStore.email() != null

    override suspend fun run(): Result<Unit> =
        syncRunner.run()
}
