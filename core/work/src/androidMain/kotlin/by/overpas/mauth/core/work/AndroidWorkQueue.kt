package by.overpas.mauth.core.work

import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.workDataOf
import java.util.concurrent.TimeUnit

internal class AndroidWorkQueue(private val workManager: WorkManager) {

    private val constraints = Constraints.Builder()
        .setRequiredNetworkType(NetworkType.CONNECTED)
        .build()

    fun apply(
        id: String,
        isOn: Boolean,
    ) {
        if (isOn) {
            workManager.enqueueUniquePeriodicWork(
                uniqueWorkName = id,
                existingPeriodicWorkPolicy = ExistingPeriodicWorkPolicy.KEEP,
                request = PeriodicWorkRequestBuilder<WorkRunner>(1, TimeUnit.DAYS)
                    .setConstraints(constraints)
                    .setInputData(workDataOf(WORK_ID_KEY to id))
                    .build(),
            )
        } else {
            workManager.cancelUniqueWork(id)
            workManager.cancelUniqueWork("$id$BACKGROUND_SUFFIX")
        }
    }

    fun runInBackground(id: String) {
        workManager.enqueueUniqueWork(
            uniqueWorkName = "$id$BACKGROUND_SUFFIX",
            existingWorkPolicy = ExistingWorkPolicy.KEEP,
            request = OneTimeWorkRequestBuilder<WorkRunner>()
                .setConstraints(constraints)
                .setInputData(workDataOf(WORK_ID_KEY to id))
                .build(),
        )
    }

    private companion object {

        const val BACKGROUND_SUFFIX = ".background"
    }
}
