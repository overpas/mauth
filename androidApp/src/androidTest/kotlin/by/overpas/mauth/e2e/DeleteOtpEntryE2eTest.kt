package by.overpas.mauth.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.MainActivity
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.mauth.core.ui.test.step
import by.overpas.mauth.feature.add.manual.ui.AddManualPage
import by.overpas.mauth.feature.main.menu.ui.MainMenuPage
import by.overpas.mauth.feature.otp.ui.OtpPage
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class DeleteOtpEntryE2eTest {

    @Test
    fun deleteConfirmationClosesAfterEntryIsDeleted() =
        runE2eTest<MainActivity> {
            step("Click Add button") {
                MainMenuPage.clickAddButton()
                AddManualPage.assertAddManualRootContainerIsDisplayed()
            }

            step("Enter OTP data") {
                AddManualPage.typeName("bob@example.com")
                AddManualPage.typeIssuer("Example")
                AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
                AddManualPage.assertSaveButtonIsEnabled()
            }

            step("Click Save button") {
                AddManualPage.clickSave()
                MainMenuPage.assertMainMenuRootContainerIsDisplayed()
                OtpPage.assertFirstOtpIsNotEmpty()
            }

            step("Long click first OTP") {
                OtpPage.longClickFirstOtp()
                OtpPage.assertDeleteMenuItemIsDisplayed()
            }

            step("Click Delete menu item") {
                OtpPage.clickDeleteMenuItem()
                OtpPage.assertDeleteConfirmButtonIsDisplayed()
            }

            step("Click Delete confirm button") {
                OtpPage.clickDeleteConfirmButton()
                OtpPage.assertDeleteConfirmButtonDoesNotExist()
            }
        }
}
