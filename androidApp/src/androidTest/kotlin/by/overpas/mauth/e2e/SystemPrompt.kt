package by.overpas.mauth.e2e

import android.view.KeyEvent
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until

private const val SYSTEM_UI_PACKAGE = "com.android.systemui"
private const val PIN_FIELD_ID = "lockPassword"
private const val PROMPT_TIMEOUT_MILLIS = 10_000L
private const val MAX_CANCEL_PRESSES = 3

object SystemPrompt {

    private val pinField = By.res(SYSTEM_UI_PACKAGE, PIN_FIELD_ID)

    @OptIn(ExperimentalTestApi::class)
    fun enterPin(
        composeUiTest: ComposeUiTest,
        pin: String,
    ) {
        composeUiTest.waitForIdle()
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        check(device.wait(Until.hasObject(pinField), PROMPT_TIMEOUT_MILLIS)) {
            "The system prompt asks for no PIN"
        }
        pin.forEach { digit -> device.pressKeyCode(KeyEvent.KEYCODE_0 + digit.digitToInt()) }
        device.pressEnter()
        check(device.wait(Until.gone(pinField), PROMPT_TIMEOUT_MILLIS)) {
            "The system prompt did not close"
        }
    }

    @OptIn(ExperimentalTestApi::class)
    fun cancel(composeUiTest: ComposeUiTest) {
        composeUiTest.waitForIdle()
        val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
        check(device.wait(Until.hasObject(pinField), PROMPT_TIMEOUT_MILLIS)) {
            "The system prompt asks for no PIN"
        }
        repeat(MAX_CANCEL_PRESSES) {
            if (device.hasObject(pinField)) {
                device.pressBack()
            }
        }
        check(device.wait(Until.gone(pinField), PROMPT_TIMEOUT_MILLIS)) {
            "The system prompt did not close"
        }
    }
}
