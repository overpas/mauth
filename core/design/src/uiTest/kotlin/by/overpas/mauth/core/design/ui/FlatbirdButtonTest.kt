package by.overpas.mauth.core.design.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isNotEnabled
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_plus
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertMatches
import com.atiurin.ultron.extensions.click
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FlatbirdButtonTest : ComposeUiTestBase() {

    @Test
    fun clickIsReported() =
        runUltronUiTest {
            val clicks = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    FlatbirdButton(
                        text = "Add account",
                        onClick = { clicks += "add" },
                        modifier = Modifier.testTag("button"),
                        icon = Res.drawable.ic_plus,
                    )
                }
            }

            hasTestTag("button").click()

            assertEquals(listOf("add"), clicks)
        }

    @Test
    fun disabledButtonIsNotEnabledAndDoesNotReportClicks() =
        runUltronUiTest {
            val clicks = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    FlatbirdButton(
                        text = "Save account",
                        onClick = { clicks += "save" },
                        modifier = Modifier.testTag("button"),
                        enabled = false,
                    )
                }
            }

            hasTestTag("button").click()

            assertEquals(emptyList(), clicks)
            hasTestTag("button").assertMatches(isNotEnabled())
        }
}
