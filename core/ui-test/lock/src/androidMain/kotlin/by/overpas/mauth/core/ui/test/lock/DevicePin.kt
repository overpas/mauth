package by.overpas.mauth.core.ui.test.lock

import android.os.ParcelFileDescriptor
import androidx.test.platform.app.InstrumentationRegistry

object DevicePin {

    fun set(pin: String) {
        runShellCommand("locksettings set-pin $pin")
    }

    fun clear(pin: String) {
        runShellCommand("locksettings clear --old $pin")
    }

    private fun runShellCommand(command: String) {
        val output = InstrumentationRegistry.getInstrumentation()
            .uiAutomation
            .executeShellCommand(command)
        ParcelFileDescriptor.AutoCloseInputStream(output).use { stream -> stream.readBytes() }
    }
}
