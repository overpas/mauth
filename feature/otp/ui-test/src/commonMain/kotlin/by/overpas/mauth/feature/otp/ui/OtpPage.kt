package by.overpas.mauth.feature.otp.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.ui.test.textIsNotEmpty
import by.overpas.mauth.feature.otp.OtpComponent
import com.atiurin.ultron.extensions.assertExists
import com.atiurin.ultron.extensions.assertIsDisplayed

object OtpPage {

    private val firstOtp = hasTestTag(OtpTags.code(0))

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(component: OtpComponent) {
        setContent {
            OtpUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun assertFirstOtpEquals(value: String) {
        firstOtp
            .assertIsDisplayed()
            .assertTextEquals(value)
    }

    fun assertFirstOtpIsNotEmpty() {
        (firstOtp and textIsNotEmpty()).assertExists()
    }
}
