package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.lock.LockSettings

class FakeLockSettings(var enabled: Result<Boolean> = Result.success(false)) : LockSettings {

    override suspend fun isEnabled(): Result<Boolean> =
        enabled

    override suspend fun setEnabled(isEnabled: Boolean): Result<Unit> {
        enabled = Result.success(isEnabled)
        return Result.success(Unit)
    }
}
