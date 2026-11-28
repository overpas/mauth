package by.overpas.mauth.core.work

import by.overpas.mauth.core.arch.di.MainDispatcher
import com.arkivanov.essenty.lifecycle.Lifecycle
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import platform.UIKit.UIApplication

@Inject
@SingleIn(AppScope::class)
internal class IosWorkScheduler(
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
    private val iosPeriodicWork: IosPeriodicWork,
    private val backgroundWorks: Set<BackgroundWork>,
    private val workRequestServer: WorkRequestServer,
) : WorkScheduler {

    override suspend fun runWith(lifecycle: Lifecycle) {
        val application = UIApplication.sharedApplication
        coroutineScope {
            launch { workRequestServer.serve { job -> application.keepAliveUntilDone(job) } }
            backgroundWorks.forEach { work ->
                iosPeriodicWork.register(work.id) { task ->
                    val job = launch {
                        updateSchedule(work)
                        task.setTaskCompletedWithSuccess(work.run().isSuccess)
                    }
                    task.expirationHandler = {
                        job.cancel()
                        task.setTaskCompletedWithSuccess(false)
                    }
                }
            }
            backgroundWorks.forEach { work -> updateSchedule(work) }
            lifecycle.stops().flowOn(mainDispatcher).collect {
                val job = launch {
                    backgroundWorks
                        .filter { work -> work.isEnabled() }
                        .forEach { work -> work.run() }
                }
                application.keepAliveUntilDone(job)
            }
        }
    }

    override suspend fun runNow(id: String): Result<Unit> =
        workRequestServer.run(id)

    override fun schedulePeriodic(id: String) {
        iosPeriodicWork.schedule(id)
    }

    override fun cancel(id: String) {
        iosPeriodicWork.cancel(id)
    }

    private suspend fun updateSchedule(work: BackgroundWork) {
        if (work.isEnabled()) {
            iosPeriodicWork.schedule(work.id)
        } else {
            iosPeriodicWork.cancel(work.id)
        }
    }
}

private fun UIApplication.keepAliveUntilDone(job: Job) {
    val identifier = beginBackgroundTaskWithExpirationHandler { job.cancel() }
    job.invokeOnCompletion { endBackgroundTask(identifier) }
}
