package by.overpas.mauth.smoke

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import java.util.regex.Pattern

private const val FIND_TIMEOUT_MILLIS = 15_000L
private val NON_EMPTY_TEXT = Pattern.compile(".+")

object SmokeDevice {

    private fun find(tag: String): UiObject2 =
        checkNotNull(device().wait(Until.findObject(By.res(tag)), FIND_TIMEOUT_MILLIS)) {
            "The screen shows no node with the resource id $tag"
        }

    fun assertDisplayed(tag: String) {
        find(tag)
    }

    fun assertChecked(tag: String) {
        check(device().wait(Until.hasObject(By.res(tag).checked(true)), FIND_TIMEOUT_MILLIS)) {
            "The node with the resource id $tag is not checked"
        }
    }

    fun assertHasText(tag: String) {
        check(
            device().wait(
                Until.hasObject(By.res(tag).hasDescendant(By.text(NON_EMPTY_TEXT))),
                FIND_TIMEOUT_MILLIS,
            ),
        ) {
            "The node with the resource id $tag shows no text"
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
