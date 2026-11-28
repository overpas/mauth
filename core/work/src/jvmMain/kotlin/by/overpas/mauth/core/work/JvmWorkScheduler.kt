package by.overpas.mauth.core.work

import com.arkivanov.essenty.lifecycle.Lifecycle
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Inject
@SingleIn(AppScope::class)
internal class JvmWorkScheduler(
    private val backgroundWorks: Set<BackgroundWork>,
    private val workRequestServer: WorkRequestServer,
) : WorkScheduler {

    override suspend fun runWith(lifecycle: Lifecycle) {
        coroutineScope {
            launch { workRequestServer.serve() }
            backgroundWorks.filter { work -> work.isEnabled() }.forEach { work -> work.run() }
        }
    }

    override suspend fun runNow(id: String): Result<Unit> =
        workRequestServer.run(id)

    override fun schedulePeriodic(id: String) =
        Unit

    override fun cancel(id: String) =
        Unit
}
