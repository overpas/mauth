package by.overpas.mauth.core.work

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.work.WorkManager
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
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
        works.forEach { work ->
            scope.launch {
                work.enabled
                    .toWorkStates(runsAtStart = false)
                    .collect { state -> queue.apply(work.id, state) }
            }
        }
        processLifecycle.addObserver(
            LifecycleEventObserver { _, event ->
                if (event == Lifecycle.Event.ON_STOP) {
                    scope.launch {
                        works.filter { work -> work.enabled.first() }
                            .forEach { work -> queue.runInBackground(work.id) }
                    }
                }
            },
        )
    }
}
