package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertIsDisplayed
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class NumberedStepTest : ComposeUiTestBase() {

    @Test
    fun textIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    NumberedStep(number = 2, text = "Tap Export accounts.")
                }
            }

            hasText("Tap Export accounts.").assertIsDisplayed()
        }
}
