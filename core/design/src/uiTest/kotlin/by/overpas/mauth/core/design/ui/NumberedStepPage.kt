package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import com.atiurin.ultron.extensions.assertIsDisplayed

object NumberedStepPage {

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(
        number: Int,
        text: String,
    ) {
        setContent {
            FlatbirdTheme {
                NumberedStep(number = number, text = text)
            }
        }
    }

    fun assertTextIsDisplayed(text: String) {
        hasText(text).assertIsDisplayed()
    }
}
