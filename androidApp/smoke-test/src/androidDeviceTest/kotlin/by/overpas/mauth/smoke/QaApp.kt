package by.overpas.mauth.smoke

private const val PACKAGE = "by.overpas.mauth.qa"

object QaApp {

    fun start() {
        SmokeDevice.shell("monkey -p $PACKAGE -c android.intent.category.LAUNCHER 1")
    }

    fun forceStop() {
        SmokeDevice.shell("am force-stop $PACKAGE")
    }

    fun clearData() {
        SmokeDevice.shell("pm clear $PACKAGE")
    }
}
