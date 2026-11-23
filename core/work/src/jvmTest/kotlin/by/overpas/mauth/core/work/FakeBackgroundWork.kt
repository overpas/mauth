package by.overpas.mauth.core.work

import kotlinx.coroutines.CompletableDeferred

internal class FakeBackgroundWork(
    override val id: String,
    var isTurnedOn: Boolean,
    private val gate: CompletableDeferred<Unit> = CompletableDeferred(Unit),
) : BackgroundWork {

    var runCount = 0
        private set

    override suspend fun isEnabled(): Boolean =
        isTurnedOn

    override suspend fun run(): Result<Unit> {
        gate.await()
        runCount++
        return Result.success(Unit)
    }
}
