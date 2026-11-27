package by.overpas.mauth.e2e

import android.os.ParcelFileDescriptor
import androidx.test.platform.app.InstrumentationRegistry
import by.overpas.mauth.App
import kotlinx.coroutines.test.runTest
import org.junit.rules.ExternalResource

class DevicePinAndAppLockRule(private val pin: String) : ExternalResource() {

    override fun before() {
        runShellCommand("locksettings set-pin $pin")
    }

    override fun after() {
        val failures = mutableListOf<Throwable>()
        runTest { App.appEntryPoint.appLock.setOn(false).onFailure(failures::add) }
        runShellCommand("locksettings clear --old $pin")
        failures.forEach { failure -> throw failure }
    }

    private fun runShellCommand(command: String) {
        val output = InstrumentationRegistry.getInstrumentation()
            .uiAutomation
            .executeShellCommand(command)
        ParcelFileDescriptor.AutoCloseInputStream(output).use { stream -> stream.readBytes() }
    }
}
