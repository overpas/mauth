package by.overpas.mauth.core.lock

interface AppLockStatus {

    suspend fun isOn(): Boolean
}
