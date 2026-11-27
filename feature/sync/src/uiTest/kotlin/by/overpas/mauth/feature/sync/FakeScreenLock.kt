package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.lock.ScreenLock

class FakeScreenLock : ScreenLock {

    override val isSupported: Boolean = true

    override fun isSet(): Boolean =
        true

    override fun openSettings() =
        Unit
}
