package by.overpas.mauth.core.sync.work

import by.overpas.mauth.core.work.WorkScheduler
import dev.zacsweers.metro.Inject

@Inject
internal class WorkSyncRequester(private val workScheduler: WorkScheduler) : SyncRequester {

    override suspend fun runNow(): Result<Unit> =
        workScheduler.runNow(SYNC_WORK_ID)
}
