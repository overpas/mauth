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

@Inject
@SingleIn(AppScope::class)
internal class AndroidWorkScheduler(
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
    private val androidPeriodicWork: AndroidPeriodicWork,
    private val backgroundWorks: Set<BackgroundWork>,
    private val workRequestServer: WorkRequestServer,
) : WorkScheduler {

    override suspend fun runWith(lifecycle: Lifecycle) {
        coroutineScope {
            launch { workRequestServer.serve() }
            backgroundWorks.forEach { work ->
                if (work.isEnabled()) {
                    androidPeriodicWork.schedule(work.id)
                } else {
                    androidPeriodicWork.cancel(work.id)
                }
            }
            lifecycle.stops().flowOn(mainDispatcher).collect {
                backgroundWorks.filter { work -> work.isEnabled() }.forEach { work ->
                    androidPeriodicWork.runOnce(
                        work.id,
                    )
                }
            }
        }
    }

    override suspend fun runNow(id: String): Result<Unit> =
        workRequestServer.run(id)

    override fun schedulePeriodic(id: String) {
        androidPeriodicWork.schedule(id)
    }

    override fun cancel(id: String) {
        androidPeriodicWork.cancel(id)
    }
}
