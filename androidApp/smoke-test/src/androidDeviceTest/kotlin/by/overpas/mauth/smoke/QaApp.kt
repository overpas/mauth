package by.overpas.mauth.smoke

import by.overpas.mauth.core.ui.test.lock.DeviceShell

private const val PACKAGE = "by.overpas.mauth.qa"

object QaApp {

    fun start() {
        check(DeviceShell.run("pm path $PACKAGE").isNotBlank()) {
            "The device has no installed package $PACKAGE"
        }
        DeviceShell.run("monkey -p $PACKAGE -c android.intent.category.LAUNCHER 1")
    }

    fun forceStop() {
        DeviceShell.run("am force-stop $PACKAGE")
    }

    fun clearData() {
        DeviceShell.run("pm clear $PACKAGE")
    }
}
