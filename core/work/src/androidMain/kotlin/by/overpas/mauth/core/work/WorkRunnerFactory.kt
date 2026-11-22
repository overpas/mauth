package by.overpas.mauth.core.work

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import dev.zacsweers.metro.Inject

@Inject
internal class WorkRunnerFactory(private val backgroundWorks: Set<BackgroundWork>) :
    WorkerFactory() {

    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters,
    ): ListenableWorker? =
        if (workerClassName == WorkRunner::class.java.name) {
            WorkRunner(
                context = appContext,
                workerParameters = workerParameters,
                backgroundWorks = backgroundWorks,
            )
        } else {
            null
        }
}
