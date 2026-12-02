package by.overpas.mauth.core.lock

import by.overpas.mauth.core.lock.screen.ScreenLock

internal class FakeScreenLock(
    override val isSupported: Boolean = true,
    private val hasLock: Boolean = true,
) : ScreenLock {

    override fun isSet(): Boolean =
        hasLock

    override fun openSettings() =
        Unit
}
