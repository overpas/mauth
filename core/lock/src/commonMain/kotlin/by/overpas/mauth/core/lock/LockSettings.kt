package by.overpas.mauth.core.lock

internal interface LockSettings {

    suspend fun isEnabled(): Result<Boolean>

    suspend fun setEnabled(isEnabled: Boolean): Result<Unit>
}
