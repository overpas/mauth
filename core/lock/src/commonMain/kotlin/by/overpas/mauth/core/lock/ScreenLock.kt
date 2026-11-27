package by.overpas.mauth.core.lock

interface ScreenLock {

    val isSupported: Boolean

    fun isSet(): Boolean

    fun openSettings()
}
