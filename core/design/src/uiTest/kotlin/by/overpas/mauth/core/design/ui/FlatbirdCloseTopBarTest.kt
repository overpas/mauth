package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.click
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FlatbirdCloseTopBarTest : ComposeUiTestBase() {

    @Test
    fun titleIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdCloseTopBar(
                        title = "Export accounts",
                        closeDescription = "Close",
                        onCloseClick = {},
                        closeTag = "close",
                        titleTag = "title",
                    )
                }
            }

            hasTestTag("title").assertTextEquals("Export accounts")
        }

    @Test
    fun closeButtonIsNamed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdCloseTopBar(
                        title = "Export accounts",
                        closeDescription = "Close",
                        onCloseClick = {},
                        closeTag = "close",
                        titleTag = "title",
                    )
                }
            }

            hasContentDescription("Close").assertIsDisplayed()
        }

    @Test
    fun closeClickIsReported() =
        runUltronUiTest {
            val clicks = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    FlatbirdCloseTopBar(
                        title = "Export accounts",
                        closeDescription = "Close",
                        onCloseClick = { clicks += "close" },
                        closeTag = "close",
                        titleTag = "title",
                    )
                }
            }

            hasTestTag("close").click()

            assertEquals(listOf("close"), clicks)
        }
}
