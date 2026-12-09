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
        val sut = LockScreenPage
        QaApp.start()
        AccountsPage.clickMoreButton()
        AccountsPage.clickMoreMenuAppLockItem()
        AppLockSettingsPage.clickSwitch()
        SystemPrompt.enterPin(PIN)
        AppLockSettingsPage.waitForSwitchOn()
        QaApp.forceStop()
        QaApp.start()
        SystemPrompt.cancel()

        sut.clickUnlockButton()
        SystemPrompt.enterPin(PIN)

        AccountsPage.assertRootContainerIsDisplayed()
    }
}
