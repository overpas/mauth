package by.overpas.mauth.feature.lock

import by.overpas.mauth.core.lock.screen.ScreenLock

class FakeScreenLock(
    override val isSupported: Boolean = true,
    var isScreenLockSet: Boolean = true,
) : ScreenLock {

    var openSettingsCount = 0
        private set

    override fun isSet(): Boolean =
        isScreenLockSet

    override fun openSettings() {
        openSettingsCount++
    }
}
