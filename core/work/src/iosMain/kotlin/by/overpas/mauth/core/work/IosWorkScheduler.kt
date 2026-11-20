package by.overpas.mauth.core.work

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import platform.Foundation.NSNotificationCenter
import platform.Foundation.NSOperationQueue
import platform.UIKit.UIApplication
import platform.UIKit.UIApplicationDidEnterBackgroundNotification

internal class IosWorkScheduler(
    private val works: Set<BackgroundWork>,
    private val dispatcher: CoroutineDispatcher,
) : WorkScheduler {

    private val tasks = IosBackgroundTasks()

    override fun start() {
        val scope = CoroutineScope(SupervisorJob() + dispatcher)
        works.forEach { work ->
            tasks.register(work.id) { task ->
                val job = scope.launch {
                    schedule(work)
                    task.setTaskCompletedWithSuccess(work.run().isSuccess)
                }
                task.expirationHandler = {
                    job.cancel()
                    task.setTaskCompletedWithSuccess(false)
                }
            }
            scope.launch { schedule(work) }
        }
        NSNotificationCenter.defaultCenter.addObserverForName(
            name = UIApplicationDidEnterBackgroundNotification,
            `object` = null,
            queue = NSOperationQueue.mainQueue,
        ) {
            val application = UIApplication.sharedApplication
            val job = scope.launch {
                works.filter { work -> schedule(work) }.forEach { work -> work.run() }
            }
            val identifier = application.beginBackgroundTaskWithExpirationHandler { job.cancel() }
            job.invokeOnCompletion { application.endBackgroundTask(identifier) }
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
