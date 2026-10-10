package by.overpas.mauth.core.design.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_plus
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.click
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FloatingActionButtonTest : ComposeUiTestBase() {

    @Test
    fun labelIsDisplayedWhenExtended() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FloatingActionButton(
                        label = "Add account",
                        icon = Res.drawable.ic_plus,
                        isExtended = true,
                        onClick = {},
                    )
                }
            }

            hasText("Add account").assertIsDisplayed()
        }

    @Test
    fun labelDoesNotExistWhenCompact() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FloatingActionButton(
                        label = "Add account",
                        icon = Res.drawable.ic_plus,
                        isExtended = false,
                        onClick = {},
                    )
                }
            }

            hasText("Add account").assertDoesNotExist()
        }

    @Test
    fun compactClickIsReported() =
        runUltronUiTest {
            val clicks = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    FloatingActionButton(
                        label = "Add account",
                        icon = Res.drawable.ic_plus,
                        isExtended = false,
                        onClick = { clicks += "add" },
                        modifier = Modifier.testTag("fab"),
                    )
                }
            }

            hasTestTag("fab").click()

            assertEquals(listOf("add"), clicks)
        }
}
