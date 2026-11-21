package by.overpas.mauth.core.work

import com.arkivanov.essenty.lifecycle.Lifecycle

internal class JvmWorkScheduler(private val works: Set<BackgroundWork>) : WorkScheduler {

    override suspend fun start(lifecycle: Lifecycle) {
        works.filter { work -> work.isOn() }.forEach { work -> work.run() }
    }
}
