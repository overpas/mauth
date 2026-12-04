package by.overpas.mauth.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.MainActivity
import by.overpas.mauth.core.ui.test.lock.SystemPrompt
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import by.overpas.mauth.feature.add.manual.ui.AddManualPage
import by.overpas.mauth.feature.export.ui.ExportPickPage
import by.overpas.mauth.feature.lock.ui.AppLockSettingsPage
import by.overpas.mauth.feature.lock.ui.LockScreenPage
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

private const val PIN = "1111"

@OptIn(ExperimentalTestApi::class)
class AppLockE2eTest {

    @get:Rule
    val devicePinAndAppLockRule = DevicePinAndAppLockRule(PIN)

    @Test
    fun lockAsksForTheDeviceScreenLockUntilTheUserTurnsItOff() =
        runE2eTest<MainActivity>(testTimeout = 2.minutes) {
            step("Click Add account button") {
                AccountsPage.clickAddButton()
                AccountsPage.assertAddMenuManualItemIsDisplayed()
            }

            step("Click Enter manually") {
                AccountsPage.clickAddMenuManualItem()
                AddManualPage.assertAddManualRootContainerIsDisplayed()
            }

            step("Enter account data") {
                AddManualPage.typeName("bob@example.com")
                AddManualPage.typeIssuer("Example")
                AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
                AddManualPage.assertSaveButtonIsEnabled()
            }

            step("Click Save button") {
                AddManualPage.clickSave()
                AccountsPage.assertRootContainerIsDisplayed()
                AccountsPage.assertFirstAccountIsNotEmpty()
            }

            step("Click More button") {
                AccountsPage.clickMoreButton()
                AccountsPage.assertMoreMenuAppLockItemIsDisplayed()
            }

            step("Click App lock") {
                AccountsPage.clickMoreMenuAppLockItem()
                AppLockSettingsPage.assertIsDisplayed()
            }

            step("Turn the lock on") {
                AppLockSettingsPage.clickSwitch()
                waitForIdle()
                SystemPrompt.enterPin(PIN)
                AppLockSettingsPage.assertSwitchIsOn()
            }

            step("Click Back button") {
                AppLockSettingsPage.clickBackButton()
                AccountsPage.assertRootContainerIsDisplayed()
            }

            step("Click More button again") {
                AccountsPage.clickMoreButton()
                AccountsPage.assertMoreMenuExportItemIsDisplayed()
            }

            step("Click Export accounts") {
                AccountsPage.clickMoreMenuExportItem()
                waitForIdle()
                SystemPrompt.enterPin(PIN)
                ExportPickPage.assertIsDisplayed()
            }

            step("Click Close button") {
                ExportPickPage.clickCloseButton()
                AccountsPage.assertRootContainerIsDisplayed()
            }

            step("Leave mAuth for 30 seconds and open it again") {
                SystemNavigation.leaveAndOpenAgain(31.seconds)
                LockScreenPage.assertIsDisplayed()
            }

            step("Cancel the prompt that shows at once") {
                waitForIdle()
                SystemPrompt.cancel()
                LockScreenPage.assertIsDisplayed()
            }

            step("Click Unlock and unlock mAuth") {
                LockScreenPage.clickUnlockButton()
                waitForIdle()
                SystemPrompt.enterPin(PIN)
                AccountsPage.assertRootContainerIsDisplayed()
            }

            step("Click More button and App lock") {
                AccountsPage.clickMoreButton()
                AccountsPage.clickMoreMenuAppLockItem()
                AppLockSettingsPage.assertSwitchIsOn()
            }

            step("Turn the lock off") {
                AppLockSettingsPage.clickSwitch()
                waitForIdle()
                SystemPrompt.enterPin(PIN)
                AppLockSettingsPage.assertSwitchIsOff()
            }
        }
}
