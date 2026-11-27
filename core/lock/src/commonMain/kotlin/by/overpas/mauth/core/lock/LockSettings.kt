package by.overpas.mauth.core.lock

interface LockSettings {

    suspend fun isEnabled(): Result<Boolean>

    suspend fun setEnabled(isEnabled: Boolean): Result<Unit>
}
