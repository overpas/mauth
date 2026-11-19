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
        state: WorkState,
    ) {
        if (state.isOn) {
            workManager.enqueueUniquePeriodicWork(
                uniqueWorkName = id,
                existingPeriodicWorkPolicy = ExistingPeriodicWorkPolicy.KEEP,
                request = PeriodicWorkRequestBuilder<WorkRunner>(1, TimeUnit.DAYS)
                    .setConstraints(constraints)
                    .setInputData(workDataOf(WORK_ID_KEY to id))
                    .build(),
            )
            if (state.isDue) {
                enqueueOnce(name = "$id$NOW_SUFFIX", id = id)
            }
        } else {
            workManager.cancelUniqueWork(id)
            workManager.cancelUniqueWork("$id$NOW_SUFFIX")
            workManager.cancelUniqueWork("$id$BACKGROUND_SUFFIX")
        }
    }

    fun runInBackground(id: String) {
        enqueueOnce(name = "$id$BACKGROUND_SUFFIX", id = id)
    }

    private fun enqueueOnce(
        name: String,
        id: String,
    ) {
        workManager.enqueueUniqueWork(
            uniqueWorkName = name,
            existingWorkPolicy = ExistingWorkPolicy.KEEP,
            request = OneTimeWorkRequestBuilder<WorkRunner>()
                .setConstraints(constraints)
                .setInputData(workDataOf(WORK_ID_KEY to id))
                .build(),
        )
    }

    private companion object {

        const val NOW_SUFFIX = ".now"
        const val BACKGROUND_SUFFIX = ".background"
    }
}
