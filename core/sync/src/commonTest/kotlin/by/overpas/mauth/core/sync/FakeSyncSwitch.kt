package by.overpas.mauth.core.sync

internal class FakeSyncSwitch(override val isOn: Boolean) : SyncSwitch {

    var turnOffCount = 0
        private set

    override fun turnOn(email: String) =
        Unit

    override suspend fun turnOff() {
        turnOffCount++
    }
}
