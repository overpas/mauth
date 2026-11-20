package by.overpas.mauth.core.sync

import by.overpas.mauth.core.google.GoogleAccountStore
import by.overpas.mauth.core.work.BackgroundWork

private const val WORK_ID = "by.overpas.mauth.sync"

internal class SyncWork(
    private val accountStore: GoogleAccountStore,
    private val syncRun: SyncRun,
) : BackgroundWork {

    override val id: String = WORK_ID

    override suspend fun isOn(): Boolean =
        accountStore.email() != null

    override suspend fun run(): Result<Unit> =
        syncRun.run()
}
