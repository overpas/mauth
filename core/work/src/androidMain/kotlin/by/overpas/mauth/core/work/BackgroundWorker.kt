package by.overpas.mauth.core.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

internal const val WORK_ID_KEY = "work-id"

internal class BackgroundWorker(
    context: Context,
    workerParameters: WorkerParameters,
    private val backgroundWorks: Set<BackgroundWork>,
) : CoroutineWorker(context, workerParameters) {

    override suspend fun doWork(): Result {
        val work = backgroundWorks.firstOrNull { it.id == inputData.getString(WORK_ID_KEY) }
        return if (work != null && work.run().isSuccess) {
            Result.success()
        } else {
            Result.failure()
        }
    }
}
