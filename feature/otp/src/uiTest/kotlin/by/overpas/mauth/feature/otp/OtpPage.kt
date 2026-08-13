package by.overpas.mauth.feature.otp

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag

@OptIn(ExperimentalTestApi::class)
class OtpPage(
    private val composeUiTest: ComposeUiTest,
    private val component: OtpComponent,
) {

    fun setContent() = with(composeUiTest) {
        setContent {
            OtpUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun assertDisplayedOtpEquals(value: String) = with(composeUiTest) {
        onNodeWithTag(Tags.OTP_TEXT)
            .assertIsDisplayed()
            .assertTextEquals(value)
    }
}
