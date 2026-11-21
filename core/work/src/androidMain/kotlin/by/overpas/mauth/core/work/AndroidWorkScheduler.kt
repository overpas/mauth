package by.overpas.mauth.core.work

import by.overpas.mauth.core.arch.di.MainDispatcher
import com.arkivanov.essenty.lifecycle.Lifecycle
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.flowOn

@Inject
@SingleIn(AppScope::class)
internal class AndroidWorkScheduler(
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
    private val queue: AndroidWorkQueue,
    private val works: Set<BackgroundWork>,
) : WorkScheduler {

    override suspend fun start(lifecycle: Lifecycle) {
        works.forEach { work ->
            if (work.isEnabled()) {
                queue.schedulePeriodic(work.id)
            } else {
                queue.cancel(work.id)
            }
        }
        lifecycle.stops().flowOn(mainDispatcher).collect {
            works.filter { work -> work.isEnabled() }.forEach { work ->
                queue.runInBackground(
                    work.id,
                )
            }
        }
    }

    override fun schedulePeriodic(id: String) {
        queue.schedulePeriodic(id)
    }

    override fun cancel(id: String) {
        queue.cancel(id)
    }
}
