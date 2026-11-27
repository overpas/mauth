package by.overpas.mauth.feature.lock

import by.overpas.mauth.core.lock.LockSettings

class FakeLockSettings(
    var enabled: Result<Boolean> = Result.success(false),
    private val writeFailure: Throwable? = null,
) : LockSettings {

    var writeCount = 0
        private set

    override suspend fun isEnabled(): Result<Boolean> =
        enabled

    override suspend fun setEnabled(isEnabled: Boolean): Result<Unit> {
        writeCount++
        return writeFailure?.let { failure -> Result.failure(failure) }
            ?: Result.success(Unit).also { enabled = Result.success(isEnabled) }
    }
}
