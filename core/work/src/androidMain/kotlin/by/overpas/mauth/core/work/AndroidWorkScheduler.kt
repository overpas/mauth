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
    private val androidWorkEnqueuer: AndroidWorkEnqueuer,
    private val backgroundWorks: Set<BackgroundWork>,
    private val workRequestServer: WorkRequestServer,
) : WorkScheduler {

    override suspend fun runWith(lifecycle: Lifecycle) {
        coroutineScope {
            launch { workRequestServer.serve() }
            backgroundWorks.forEach { work ->
                if (work.isEnabled()) {
                    androidWorkEnqueuer.schedule(work.id)
                } else {
                    androidWorkEnqueuer.cancel(work.id)
                }
            }
            lifecycle.stops().flowOn(mainDispatcher).collect {
                backgroundWorks.filter { work -> work.isEnabled() }.forEach { work ->
                    androidWorkEnqueuer.runOnce(
                        work.id,
                    )
                }
            }
        }
    }

    override suspend fun runNow(id: String): Result<Unit> =
        workRequestServer.run(id)

    override fun schedulePeriodic(id: String) {
        androidWorkEnqueuer.schedule(id)
    }

    override fun cancel(id: String) {
        androidWorkEnqueuer.cancel(id)
    }
}
