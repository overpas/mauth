package by.overpas.mauth.core.ui.test.lock

import android.os.ParcelFileDescriptor
import androidx.test.platform.app.InstrumentationRegistry

object DeviceShell {

    fun run(command: String): String {
        val output = InstrumentationRegistry.getInstrumentation()
            .uiAutomation
            .executeShellCommand(command)
        return ParcelFileDescriptor.AutoCloseInputStream(
            output,
        ).use { stream -> stream.readBytes().decodeToString() }
    }
}
