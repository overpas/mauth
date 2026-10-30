package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertIsDisplayed
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class FlatbirdToastTest : ComposeUiTestBase() {

    @Test
    fun textIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdToast(text = "GitHub code copied")
                }
            }

            hasText("GitHub code copied").assertIsDisplayed()
        }

    @Test
    fun textIsDisplayedWithTheProgressIcon() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdToast(text = "Reading the image…", icon = FlatbirdToastIcon.Progress)
                }
            }

            hasText("Reading the image…").assertIsDisplayed()
        }
}
