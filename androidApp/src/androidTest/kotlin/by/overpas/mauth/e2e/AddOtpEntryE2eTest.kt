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
class AddOtpEntryE2eTest {

    @Test
    fun otpCodeIsDisplayedAfterEntryIsAddedManually() =
        runE2eTest<MainActivity> {
            step("Click Add button") {
                MainMenuPage.clickAddButton()
            }

            step("Enter OTP data") {
                AddManualPage.typeName("alice@example.com")
                AddManualPage.typeIssuer("Example")
                AddManualPage.typeSecret("JBSWY3DPEHPK3PXP")
            }

            step("Click Save button") {
                AddManualPage.clickSave()
            }

            step("Assert non-empty OTP is displayed") {
                OtpPage.assertFirstOtpIsNotEmpty()
            }
        }
}
