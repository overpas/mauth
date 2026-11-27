package by.overpas.mauth.e2e

import android.content.Intent
import android.provider.Settings
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.UiDevice
import by.overpas.mauth.MainActivity
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.accounts.ui.AccountsPage
import by.overpas.mauth.feature.add.manual.ui.AddManualPage
import by.overpas.mauth.feature.export.ui.ExportPickPage
import by.overpas.mauth.feature.lock.ui.AppLockSettingsPage
import by.overpas.mauth.feature.lock.ui.LockScreenPage
import org.junit.Rule
import org.junit.Test
import kotlin.time.Duration.Companion.seconds

private const val PIN = "1111"

@OptIn(ExperimentalTestApi::class)
class AppLockE2eTest {

    @get:Rule
    val devicePinRule = DevicePinRule(PIN)

    @Test
    fun lockAsksForTheDeviceScreenLockUntilTheUserTurnsItOff() =
        runE2eTest<MainActivity> {
            val composeUiTest = this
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
                SystemPrompt.enterPin(composeUiTest, PIN)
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
                SystemPrompt.enterPin(composeUiTest, PIN)
                ExportPickPage.assertIsDisplayed()
            }

            step("Click Close button") {
                ExportPickPage.clickCloseButton()
                AccountsPage.assertRootContainerIsDisplayed()
            }

            step("Leave mAuth for 30 seconds and come back") {
                val device = UiDevice.getInstance(InstrumentationRegistry.getInstrumentation())
                val context = InstrumentationRegistry.getInstrumentation().targetContext
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK),
                )
                Thread.sleep(31.seconds.inWholeMilliseconds)
                device.pressBack()
                LockScreenPage.assertIsDisplayed()
            }

            step("Unlock mAuth") {
                SystemPrompt.enterPin(composeUiTest, PIN)
                AccountsPage.assertRootContainerIsDisplayed()
            }

            step("Click More button and App lock") {
                AccountsPage.clickMoreButton()
                AccountsPage.clickMoreMenuAppLockItem()
                AppLockSettingsPage.assertSwitchIsOn()
            }

            step("Turn the lock off") {
                AppLockSettingsPage.clickSwitch()
                SystemPrompt.enterPin(composeUiTest, PIN)
                AppLockSettingsPage.assertSwitchIsOff()
            }
        }
}
