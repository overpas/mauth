package by.overpas.mauth.feature.otp.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.waitUntilExactlyOneExists
import by.overpas.mauth.core.ui.test.node
import by.overpas.mauth.core.ui.test.textIsNotEmpty
import by.overpas.mauth.feature.otp.OtpComponent

@OptIn(ExperimentalTestApi::class)
class OtpPage(
    private val composeUiTest: ComposeUiTest,
) {

    private val otpText = node(OtpTags.OTP_TEXT)

    fun setContent(component: OtpComponent) = with(composeUiTest) {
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

    fun assertOtpIsNotEmpty() = with(composeUiTest) {
        waitUntilExactlyOneExists(
            matcher = hasTestTag(OtpTags.OTP_TEXT) and textIsNotEmpty(),
        )
    }
}
