package by.overpas.mauth.core.work

import com.arkivanov.essenty.lifecycle.Lifecycle
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn

@Inject
@SingleIn(AppScope::class)
internal class JvmWorkScheduler(private val backgroundWorks: Set<BackgroundWork>) : WorkScheduler {

    override suspend fun start(lifecycle: Lifecycle) {
        backgroundWorks.filter { work -> work.isEnabled() }.forEach { work -> work.run() }
    }

    override fun schedulePeriodic(id: String) =
        Unit

    override fun cancel(id: String) =
        Unit
}
