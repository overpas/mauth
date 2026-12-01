package by.overpas.mauth.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.MainActivity
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import by.overpas.mauth.feature.lock.ui.AppLockSettingsPage
import org.junit.Rule
import org.junit.Test

private const val PIN = "1111"

@OptIn(ExperimentalTestApi::class)
class AppLockScreenOpensE2eTest {

    @get:Rule
    val devicePinAndAppLockRule = DevicePinAndAppLockRule(PIN)

    @Test
    fun appLockScreenOpens() =
        runE2eTest<MainActivity> {
            step("Click More button") {
                AccountsPage.clickMoreButton()
                AccountsPage.assertMoreMenuAppLockItemIsDisplayed()
            }

            step("Click App lock") {
                AccountsPage.clickMoreMenuAppLockItem()
                AppLockSettingsPage.assertIsDisplayed()
                AppLockSettingsPage.assertSwitchIsOff()
            }

            step("Check the intro and the switch") {
                AppLockSettingsPage.assertIntroIsNotEmpty()
                AppLockSettingsPage.assertSwitchIsEnabled()
            }
        }
}
