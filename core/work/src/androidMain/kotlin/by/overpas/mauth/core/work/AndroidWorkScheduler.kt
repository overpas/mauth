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
    private val androidWorkQueue: AndroidWorkQueue,
    private val backgroundWorks: Set<BackgroundWork>,
) : WorkScheduler {

    override suspend fun start(lifecycle: Lifecycle) {
        backgroundWorks.forEach { work ->
            if (work.isEnabled()) {
                androidWorkQueue.schedulePeriodic(work.id)
            } else {
                androidWorkQueue.cancel(work.id)
            }
        }
        lifecycle.stops().flowOn(mainDispatcher).collect {
            backgroundWorks.filter { work -> work.isEnabled() }.forEach { work ->
                androidWorkQueue.runInBackground(
                    work.id,
                )
            }
        }
    }

    override fun schedulePeriodic(id: String) {
        androidWorkQueue.schedulePeriodic(id)
    }

    override fun cancel(id: String) {
        androidWorkQueue.cancel(id)
    }
}
