package by.overpas.mauth.core.lock

internal interface LockSettings {

    suspend fun isOn(): Result<Boolean>

    suspend fun setOn(isOn: Boolean): Result<Unit>
}
