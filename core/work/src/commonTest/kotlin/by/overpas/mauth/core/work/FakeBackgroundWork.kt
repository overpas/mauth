package by.overpas.mauth.core.work

import kotlinx.coroutines.flow.Flow

internal class FakeBackgroundWork(
    override val id: String,
    override val enabled: Flow<Boolean>,
) : BackgroundWork {

    var runCount = 0
        private set

    override suspend fun run(): Result<Unit> {
        runCount++
        return Result.success(Unit)
    }
}
