package by.overpas.mauth.core.work

import com.arkivanov.essenty.lifecycle.Lifecycle
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@Inject
@SingleIn(AppScope::class)
internal class AndroidWorkScheduler(
    private val queue: AndroidWorkQueue,
    private val works: Set<BackgroundWork>,
) : WorkScheduler {

    override suspend fun start(lifecycle: Lifecycle) {
        works.forEach { work ->
            if (work.isEnabled()) {
                queue.submit(work.id)
            } else {
                queue.cancel(work.id)
            }
        }
        lifecycle.stops().collect {
            works.filter { work -> work.isEnabled() }.forEach { work ->
                queue.runInBackground(
                    work.id,
                )
            }
        }
    }

    override fun submit(id: String) {
        queue.submit(id)
    }

    override fun cancel(id: String) {
        queue.cancel(id)
    }
}
