package by.overpas.mauth.smoke

import by.overpas.mauth.core.ui.test.lock.SystemPrompt
import org.junit.Rule
import org.junit.Test

private const val PIN = "1111"

class LockSmokeTest {

    @get:Rule
    val qaApp = QaAppRule(devicePin = PIN)

    @Test
    fun lockScreenUnlocksAfterAppRestart() {
        QaApp.start()
        AccountsPage.clickMoreButton()
        AccountsPage.clickMoreMenuAppLockItem()
        AppLockSettingsPage.assertIsDisplayed()

        AppLockSettingsPage.clickSwitch()
        SystemPrompt.enterPin(PIN)
        AppLockSettingsPage.assertSwitchIsOn()

        QaApp.forceStop()
        QaApp.start()
        SystemPrompt.cancel()
        LockScreenPage.assertUnlockButtonIsDisplayed()

        LockScreenPage.clickUnlockButton()
        SystemPrompt.enterPin(PIN)
        AccountsPage.assertRootContainerIsDisplayed()
    }
}
