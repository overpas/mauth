package by.overpas.mauth.e2e

import android.view.KeyEvent
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiDevice
import androidx.test.uiautomator.Until

private const val SYSTEM_UI_PACKAGE = "com.android.systemui"
private const val PIN_FIELD_ID = "lockPassword"
private const val PROMPT_TIMEOUT_MILLIS = 10_000L

object SystemPrompt {

    private val pinField = By.res(SYSTEM_UI_PACKAGE, PIN_FIELD_ID)

    fun enterPin(pin: String) {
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
}
