package by.overpas.mauth.core.sync

interface SyncSwitch {

    val isOn: Boolean

    fun turnOn(email: String)

    suspend fun turnOff()
}
