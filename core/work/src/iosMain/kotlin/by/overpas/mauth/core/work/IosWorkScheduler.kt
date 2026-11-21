package by.overpas.mauth.core.work

import by.overpas.mauth.core.arch.di.MainDispatcher
import com.arkivanov.essenty.lifecycle.Lifecycle
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import platform.UIKit.UIApplication

@Inject
@SingleIn(AppScope::class)
internal class IosWorkScheduler(
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
    private val tasks: IosBackgroundTasks,
    private val works: Set<BackgroundWork>,
) : WorkScheduler {

    override suspend fun start(lifecycle: Lifecycle) {
        val application = UIApplication.sharedApplication
        coroutineScope {
            works.forEach { work ->
                tasks.register(work.id) { task ->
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
            works.forEach { work -> schedule(work) }
            lifecycle.stops().flowOn(mainDispatcher).collect {
                val job = launch {
                    works.filter { work -> work.isEnabled() }.forEach { work -> work.run() }
                }
                val identifier = application.beginBackgroundTaskWithExpirationHandler {
                    job.cancel()
                }
                job.invokeOnCompletion { application.endBackgroundTask(identifier) }
            }
        }
    }

    override fun schedulePeriodic(id: String) {
        tasks.schedulePeriodic(id)
    }

    override fun cancel(id: String) {
        tasks.cancel(id)
    }

    private suspend fun schedule(work: BackgroundWork): Boolean =
        work.isEnabled().also { isEnabled ->
            if (isEnabled) {
                tasks.schedulePeriodic(work.id)
            } else {
                tasks.cancel(work.id)
            }
        }
}
