package by.overpas.mauth.core.ui.test.lock

object DevicePin {

    fun set(pin: String) {
        DeviceShell.run("locksettings set-pin $pin")
    }

    fun clear(pin: String) {
        DeviceShell.run("locksettings clear --old $pin")
    }
}
