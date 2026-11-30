package by.overpas.mauth.e2e

import by.overpas.mauth.App
import by.overpas.mauth.core.ui.test.lock.DevicePin
import kotlinx.coroutines.test.runTest
import org.junit.rules.ExternalResource

class DevicePinAndAppLockRule(private val pin: String) : ExternalResource() {

    override fun before() {
        DevicePin.set(pin)
    }

    override fun after() {
        try {
            turnLockOff()
        } finally {
            DevicePin.clear(pin)
        }
    }

    private fun turnLockOff() =
        runTest { App.appEntryPoint.appLock.setOn(false).getOrThrow() }
}
