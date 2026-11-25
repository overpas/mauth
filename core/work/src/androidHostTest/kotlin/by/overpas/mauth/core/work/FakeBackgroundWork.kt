package by.overpas.mauth.core.work

internal class FakeBackgroundWork(
    override val id: String,
    var isTurnedOn: Boolean,
) : BackgroundWork {

    var runCount = 0
        private set

    override suspend fun isEnabled(): Boolean =
        isTurnedOn

    override suspend fun run(): Result<Unit> {
        runCount++
        return Result.success(Unit)
    }
}
