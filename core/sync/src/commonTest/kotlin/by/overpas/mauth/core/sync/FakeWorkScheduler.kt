package by.overpas.mauth.core.sync

import by.overpas.mauth.core.work.WorkScheduler
import com.arkivanov.essenty.lifecycle.Lifecycle

internal class FakeWorkScheduler : WorkScheduler {

    val submitted = mutableListOf<String>()

    val cancelled = mutableListOf<String>()

    override suspend fun start(lifecycle: Lifecycle) =
        Unit

    override fun submit(id: String) {
        submitted += id
    }

    override fun cancel(id: String) {
        cancelled += id
    }
}
