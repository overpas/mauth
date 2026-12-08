package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import com.atiurin.ultron.extensions.assertIsDisplayed

object ProgressLinePage {

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(
        fraction: Float,
        description: String,
    ) {
        setContent {
            FlatbirdTheme {
                ProgressLine(fraction = fraction, description = description)
            }
        }
    }

    fun assertDescriptionIsDisplayed(description: String) {
        hasContentDescription(description).assertIsDisplayed()
    }
}
