package by.overpas.mauth.core.lock

interface AppLockSwitch {

    suspend fun isOn(): Boolean
}
