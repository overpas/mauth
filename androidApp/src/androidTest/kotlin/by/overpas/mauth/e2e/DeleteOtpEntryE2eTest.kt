package by.overpas.mauth.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.MainActivity
import by.overpas.mauth.core.ui.test.runE2eTest
import by.overpas.mauth.feature.add.manual.ui.AddManualPage
import by.overpas.mauth.feature.main.menu.ui.MainMenuPage
import by.overpas.mauth.feature.otp.ui.OtpPage
import com.atiurin.ultron.allure.step.step
import org.junit.Test

@OptIn(ExperimentalTestApi::class)
class DeleteOtpEntryE2eTest {

    @Test
    fun deleteConfirmationClosesAfterEntryIsDeleted() =
        runE2eTest<MainActivity> {
            step("Click Add button") {
                MainMenuPage.clickAddButton()
            }

            step("Enter OTP data") {
                AddManualPage.typeName("bob@example.com")
                AddManualPage.typeIssuer("Example")
                AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
            }

            step("Click Save button") {
                AddManualPage.clickSave()
            }

            step("Long click first OTP") {
                OtpPage.longClickFirstOtp()
            }

            step("Click Delete menu item") {
                OtpPage.clickDeleteMenuItem()
            }

            step("Click Delete confirm button") {
                OtpPage.clickDeleteConfirmButton()
            }

            step("Assert delete confirmation is closed") {
                OtpPage.assertDeleteConfirmButtonDoesNotExist()
            }
        }
}
