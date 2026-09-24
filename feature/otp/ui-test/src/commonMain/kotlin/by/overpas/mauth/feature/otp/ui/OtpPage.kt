package by.overpas.mauth.feature.otp.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.ui.test.textIsNotEmpty
import by.overpas.mauth.feature.otp.OtpComponent
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertExists
import com.atiurin.ultron.extensions.assertIsDisplayed

object OtpPage {

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(component: OtpComponent) {
        setContent {
            OtpUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun assertDisplayedOtpsEqual(vararg values: String) {
        values.forEachIndexed { index, value ->
            hasTestTag(OtpTags.code(index))
                .assertIsDisplayed()
                .assertTextEquals(value)
        }
        hasTestTag(OtpTags.code(values.size))
            .assertDoesNotExist()
    }

    fun assertOtpIsNotEmpty() {
        (hasTestTag(OtpTags.code(0)) and textIsNotEmpty()).assertExists()
    }
}
