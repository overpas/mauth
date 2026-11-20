package by.overpas.mauth.core.sync

interface SyncSwitch {

    suspend fun isOn(): Boolean

    suspend fun turnOn(email: String)

    suspend fun turnOff()
}
