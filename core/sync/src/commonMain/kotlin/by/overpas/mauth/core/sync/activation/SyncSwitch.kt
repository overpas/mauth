package by.overpas.mauth.core.sync.activation

interface SyncSwitch {

    suspend fun isOn(): Boolean

    suspend fun turnOn(email: String)

    suspend fun turnOff()
}
