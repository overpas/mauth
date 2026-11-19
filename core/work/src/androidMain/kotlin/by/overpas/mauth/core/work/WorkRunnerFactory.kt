package by.overpas.mauth.core.work

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import dev.zacsweers.metro.Inject

@Inject
internal class WorkRunnerFactory(private val works: Set<BackgroundWork>) : WorkerFactory() {

    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters,
    ): ListenableWorker? =
        if (workerClassName == WorkRunner::class.java.name) {
            WorkRunner(
                context = appContext,
                parameters = workerParameters,
                works = works,
            )
        } else {
            null
        }
}
