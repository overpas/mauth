package by.overpas.mauth.core.sync.activation

import by.overpas.mauth.core.work.WorkScheduler
import com.arkivanov.essenty.lifecycle.Lifecycle

internal class FakeWorkScheduler : WorkScheduler {

    val scheduled = mutableListOf<String>()

    val cancelled = mutableListOf<String>()

    override suspend fun runWith(lifecycle: Lifecycle) =
        Unit

    override suspend fun runNow(id: String): Result<Unit> =
        Result.success(Unit)

    override fun schedulePeriodic(id: String) {
        scheduled += id
    }

    override fun cancel(id: String) {
        cancelled += id
    }
}
