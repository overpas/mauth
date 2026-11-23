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
    private val iosBackgroundTasks: IosBackgroundTasks,
    private val backgroundWorks: Set<BackgroundWork>,
    private val workRequests: WorkRequests,
) : WorkScheduler {

    override suspend fun start(lifecycle: Lifecycle) {
        val application = UIApplication.sharedApplication
        coroutineScope {
            launch { workRequests.serve { job -> job.keepRunningInBackground(application) } }
            backgroundWorks.forEach { work ->
                iosBackgroundTasks.register(work.id) { task ->
                    val job = launch {
                        schedule(work)
                        task.setTaskCompletedWithSuccess(work.run().isSuccess)
                    }
                    task.expirationHandler = {
                        job.cancel()
                        task.setTaskCompletedWithSuccess(false)
                    }
                }
            }
            backgroundWorks.forEach { work -> schedule(work) }
            lifecycle.stops().flowOn(mainDispatcher).collect {
                val job = launch {
                    backgroundWorks
                        .filter { work -> work.isEnabled() }
                        .forEach { work -> work.run() }
                }
                job.keepRunningInBackground(application)
            }
        }
    }

    override suspend fun runNow(id: String): Result<Unit> =
        workRequests.run(id)

    override fun schedulePeriodic(id: String) {
        iosBackgroundTasks.schedulePeriodic(id)
    }

    override fun cancel(id: String) {
        iosBackgroundTasks.cancel(id)
    }

    private suspend fun schedule(work: BackgroundWork): Boolean =
        work.isEnabled().also { isEnabled ->
            if (isEnabled) {
                iosBackgroundTasks.schedulePeriodic(work.id)
            } else {
                iosBackgroundTasks.cancel(work.id)
            }
        }
}

private fun Job.keepRunningInBackground(application: UIApplication) {
    val identifier = application.beginBackgroundTaskWithExpirationHandler { cancel() }
    invokeOnCompletion { application.endBackgroundTask(identifier) }
}
