package by.overpas.mauth.core.work

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.work.WorkManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

internal class AndroidWorkScheduler(
    workManager: WorkManager,
    private val works: Set<BackgroundWork>,
    private val processLifecycle: Lifecycle,
    private val dispatcher: CoroutineDispatcher,
) : WorkScheduler {

    private val queue = AndroidWorkQueue(workManager)

    override fun start() {
        val scope = CoroutineScope(SupervisorJob() + dispatcher)
        scope.launch {
            works.forEach { work -> queue.apply(work.id, work.isOn()) }
        }
        processLifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_STOP) {
                    scope.launch {
                        works.forEach { work ->
                            val isOn = work.isOn()
                            queue.apply(work.id, isOn)
                            if (isOn) {
                                queue.runInBackground(work.id)
                            }
                        }
                    }
                }
            },
        )
    }
}
