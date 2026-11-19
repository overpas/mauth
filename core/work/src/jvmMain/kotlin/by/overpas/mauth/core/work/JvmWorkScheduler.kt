package by.overpas.mauth.core.work

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

internal class JvmWorkScheduler(
    private val works: Set<BackgroundWork>,
    private val dispatcher: CoroutineDispatcher,
) : WorkScheduler {

    override fun start() {
        val scope = CoroutineScope(SupervisorJob() + dispatcher)
        works.forEach { work ->
            scope.launch {
                work.enabled
                    .toWorkStates(runsAtStart = true)
                    .filter { it.isDue }
                    .collect { work.run() }
            }
        }
    }
}
