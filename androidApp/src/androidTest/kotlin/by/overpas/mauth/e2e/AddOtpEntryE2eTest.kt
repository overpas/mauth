package by.overpas.mauth.e2e

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runAndroidComposeUiTest
import androidx.test.ext.junit.runners.AndroidJUnit4
import by.overpas.mauth.MainActivity
import by.overpas.mauth.feature.add.manual.ui.AddManualPage
import by.overpas.mauth.feature.main.menu.ui.MainMenuPage
import by.overpas.mauth.feature.otp.ui.OtpPage
import org.junit.Test
import org.junit.runner.RunWith

@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class AddOtpEntryE2eTest {

    @Test
    fun otpCodeIsDisplayedAfterEntryIsAddedManually() = runAndroidComposeUiTest<MainActivity> {
        val mainMenuPage = MainMenuPage(composeUiTest = this)
        val addManualPage = AddManualPage(composeUiTest = this)
        val otpPage = OtpPage(composeUiTest = this)

        mainMenuPage.clickAddButton()

        addManualPage.typeName("alice@example.com")

        addManualPage.typeIssuer("Example")

        addManualPage.typeSecret("JBSWY3DPEHPK3PXP")

        addManualPage.clickSave()

        mainMenuPage.assertMainMenuRootContainerIsDisplayed()

        otpPage.assertOtpIsNotEmpty()
    }
}
