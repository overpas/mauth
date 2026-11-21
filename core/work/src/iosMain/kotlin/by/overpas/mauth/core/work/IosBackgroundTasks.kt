package by.overpas.mauth.core.work

import dev.zacsweers.metro.Inject
import kotlinx.cinterop.ExperimentalForeignApi
import platform.BackgroundTasks.BGAppRefreshTask
import platform.BackgroundTasks.BGAppRefreshTaskRequest
import platform.BackgroundTasks.BGTaskScheduler
import platform.Foundation.NSDate
import platform.Foundation.dateWithTimeIntervalSinceNow

private const val REFRESH_INTERVAL_SECONDS = 24.0 * 60.0 * 60.0

@Inject
internal class IosBackgroundTasks {

    fun register(
        identifier: String,
        handler: (BGAppRefreshTask) -> Unit,
    ) {
        BGTaskScheduler.sharedScheduler.registerForTaskWithIdentifier(
            identifier = identifier,
            usingQueue = null,
        ) { task -> (task as? BGAppRefreshTask)?.let(handler) }
    }

    @OptIn(ExperimentalForeignApi::class)
    fun schedulePeriodic(identifier: String) {
        val request = BGAppRefreshTaskRequest(identifier = identifier)
        request.earliestBeginDate = NSDate.dateWithTimeIntervalSinceNow(REFRESH_INTERVAL_SECONDS)
        BGTaskScheduler.sharedScheduler.submitTaskRequest(request, error = null)
    }

    fun cancel(identifier: String) {
        BGTaskScheduler.sharedScheduler.cancelTaskRequestWithIdentifier(identifier)
    }
}
