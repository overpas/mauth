package by.overpas.mauth.core.work

import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import dev.zacsweers.metro.Inject
import java.util.concurrent.TimeUnit

@Inject
internal class AndroidWorkEnqueuer(private val workManager: WorkManager) {

    private val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    fun schedule(id: String) {
        workManager.enqueueUniquePeriodicWork(
            uniqueWorkName = id,
            existingPeriodicWorkPolicy = ExistingPeriodicWorkPolicy.KEEP,
            request = PeriodicWorkRequestBuilder<BackgroundWorker>(1, TimeUnit.DAYS)
                .setInitialDelay(1, TimeUnit.DAYS)
                .setConstraints(constraints)
                .setInputData(workDataOf(WORK_ID_KEY to id))
                .build(),
        )
    }

    fun cancel(id: String) {
        workManager.cancelUniqueWork(id)
        workManager.cancelUniqueWork("$id$BACKGROUND_SUFFIX")
    }

    fun runOnce(id: String) {
        workManager.enqueueUniqueWork(
            uniqueWorkName = "$id$BACKGROUND_SUFFIX",
            existingWorkPolicy = ExistingWorkPolicy.REPLACE,
            request = OneTimeWorkRequestBuilder<BackgroundWorker>()
                .setConstraints(constraints)
                .setInputData(workDataOf(WORK_ID_KEY to id))
                .build(),
        )
    }

    private companion object {

        const val BACKGROUND_SUFFIX = ".background"
    }
}
