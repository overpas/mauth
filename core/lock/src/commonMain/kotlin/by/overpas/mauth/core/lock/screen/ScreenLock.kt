package by.overpas.mauth.core.lock.screen

interface ScreenLock {

    val isSupported: Boolean

    fun isSet(): Boolean

    fun openSettings()
}
