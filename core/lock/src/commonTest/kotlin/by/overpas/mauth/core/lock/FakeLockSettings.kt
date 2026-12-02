package by.overpas.mauth.core.lock

internal class FakeLockSettings(var storedValue: Result<Boolean> = Result.success(false)) :
    LockSettings {

    override suspend fun isOn(): Result<Boolean> =
        storedValue

    override suspend fun setOn(isOn: Boolean): Result<Unit> {
        storedValue = Result.success(isOn)
        return Result.success(Unit)
    }
}
