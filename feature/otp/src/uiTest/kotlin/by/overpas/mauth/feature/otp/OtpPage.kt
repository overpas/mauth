package by.overpas.mauth.feature.otp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import by.overpas.mauth.core.ui.test.node

@OptIn(ExperimentalTestApi::class)
class OtpPage(
    private val composeUiTest: ComposeUiTest,
    private val component: OtpComponent,
) {

    private val otpText = node(Tags.OTP_TEXT)

    fun setContent() = with(composeUiTest) {
        setContent {
            OtpUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun assertDisplayedOtpEquals(value: String) = with(composeUiTest) {
        otpText()
            .assertIsDisplayed()
            .assertTextEquals(value)
    }
}
