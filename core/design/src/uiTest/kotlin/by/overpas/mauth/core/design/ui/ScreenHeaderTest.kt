package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertIsDisplayed
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ScreenHeaderTest : ComposeUiTestBase() {

    @Test
    fun hintIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    ScreenHeader(title = "Accounts", hint = "Tap an account to copy its code.")
                }
            }

            hasText("Tap an account to copy its code.").assertIsDisplayed()
        }
}
