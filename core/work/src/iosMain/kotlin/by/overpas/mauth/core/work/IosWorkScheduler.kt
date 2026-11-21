package by.overpas.mauth.core.work

import com.arkivanov.essenty.lifecycle.Lifecycle
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import platform.UIKit.UIApplication

internal class IosWorkScheduler(private val works: Set<BackgroundWork>) : WorkScheduler {

    private val tasks = IosBackgroundTasks()

    override suspend fun start(lifecycle: Lifecycle) {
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
            lifecycle.stops().collect {
                val application = UIApplication.sharedApplication
                val job = launch {
                    works.filter { work -> schedule(work) }.forEach { work -> work.run() }
                }
                val identifier = application.beginBackgroundTaskWithExpirationHandler {
                    job.cancel()
                }
                job.invokeOnCompletion { application.endBackgroundTask(identifier) }
            }
        }
    }

    private suspend fun schedule(work: BackgroundWork): Boolean =
        work.isOn().also { isOn ->
            if (isOn) {
                tasks.submit(work.id)
            } else {
                tasks.cancel(work.id)
            }
        }
}
