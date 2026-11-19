package by.overpas.mauth.core.work

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters

internal const val WORK_ID_KEY = "work-id"

internal class WorkRunner(
    context: Context,
    parameters: WorkerParameters,
    private val works: Set<BackgroundWork>,
) : CoroutineWorker(context, parameters) {

    override suspend fun doWork(): Result {
        val work = works.firstOrNull { it.id == inputData.getString(WORK_ID_KEY) }
        return if (work != null && work.run().isSuccess) {
            Result.success()
        } else {
            Result.failure()
        }
    }
}
