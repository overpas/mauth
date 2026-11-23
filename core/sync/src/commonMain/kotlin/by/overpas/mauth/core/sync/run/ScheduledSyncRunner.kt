package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.work.WorkScheduler
import dev.zacsweers.metro.Inject

@Inject
internal class ScheduledSyncRunner(private val workScheduler: WorkScheduler) : SyncRunner {

    override suspend fun run(): Result<Unit> =
        workScheduler.runNow(SYNC_WORK_ID)
}
