package by.overpas.mauth.smoke

import android.os.ParcelFileDescriptor
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until

private const val FIND_TIMEOUT_MILLIS = 15_000L

object SmokeDevice {

    fun shell(command: String) {
        val output = InstrumentationRegistry.getInstrumentation()
            .uiAutomation
            .executeShellCommand(command)
        ParcelFileDescriptor.AutoCloseInputStream(output).use { stream -> stream.readBytes() }
    }

    fun find(tag: String): UiObject2 =
        checkNotNull(device().wait(Until.findObject(By.res(tag)), FIND_TIMEOUT_MILLIS)) {
            "The screen shows no node with the resource id $tag"
        }

    fun assertDisplayed(tag: String) {
        find(tag)
    }

    fun assertChecked(
        tag: String,
        isChecked: Boolean,
    ) {
        check(device().wait(Until.hasObject(By.res(tag).checked(isChecked)), FIND_TIMEOUT_MILLIS)) {
            "The node with the resource id $tag is not checked: $isChecked"
        }
    }

    fun click(tag: String) {
        find(tag).click()
    }

    fun typeText(
        tag: String,
        text: String,
    ) {
        find(tag).text = text
    }

    private fun device(): UiDevice =
        UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
}
