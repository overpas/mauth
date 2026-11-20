package by.overpas.mauth.core.sync

internal class FakeSyncSwitch(private val isTurnedOn: Boolean) : SyncSwitch {

    var turnOffCount = 0
        private set

    override suspend fun isOn(): Boolean =
        isTurnedOn

    override suspend fun turnOn(email: String) =
        Unit

    override suspend fun turnOff() {
        turnOffCount++
    }
}
