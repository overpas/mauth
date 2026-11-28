package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.click
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FlatbirdTopBarTest : ComposeUiTestBase() {

    @Test
    fun titleIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdTopBar(
                        title = "Add account",
                        backDescription = "Back",
                        onBackClick = {},
                        backTag = "back",
                    )
                }
            }

            hasText("Add account").assertIsDisplayed()
        }

    @Test
    fun backClickIsReported() =
        runUltronUiTest {
            val clicks = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    FlatbirdTopBar(
                        title = "Add account",
                        backDescription = "Back",
                        onBackClick = { clicks += "back" },
                        backTag = "back",
                    )
                }
            }

            hasTestTag("back").click()

            assertEquals(listOf("back"), clicks)
        }
}
