package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.lock.screen.ScreenLock

class FakeScreenLock(override val isSupported: Boolean = false) : ScreenLock {

    override fun isSet(): Boolean =
        isSupported

    override fun openSettings() =
        Unit
}
