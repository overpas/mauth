package by.overpas.mauth.core.work

import android.content.Context
import androidx.work.ListenableWorker
import androidx.work.WorkerFactory
import androidx.work.WorkerParameters
import dev.zacsweers.metro.Inject

@Inject
internal class BackgroundWorkerFactory(private val backgroundWorks: Set<BackgroundWork>) :
    WorkerFactory() {

    override fun createWorker(
        appContext: Context,
        workerClassName: String,
        workerParameters: WorkerParameters,
    ): ListenableWorker? =
        if (workerClassName == BackgroundWorker::class.java.name) {
            BackgroundWorker(
                context = appContext,
                workerParameters = workerParameters,
                backgroundWorks = backgroundWorks,
            )
        } else {
            null
        }
}
