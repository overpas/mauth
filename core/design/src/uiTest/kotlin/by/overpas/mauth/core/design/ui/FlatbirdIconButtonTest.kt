package by.overpas.mauth.core.design.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_search
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertIsNotSelected
import com.atiurin.ultron.extensions.assertIsSelected
import com.atiurin.ultron.extensions.click
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FlatbirdIconButtonTest : ComposeUiTestBase() {

    @Test
    fun clickIsReported() =
        runUltronUiTest {
            val clicks = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    FlatbirdIconButton(
                        icon = Res.drawable.ic_search,
                        contentDescription = "Search accounts",
                        onClick = { clicks += "search" },
                        modifier = Modifier.testTag("button"),
                    )
                }
            }

            hasTestTag("button").click()

            assertEquals(listOf("search"), clicks)
        }

    @Test
    fun contentDescriptionIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdIconButton(
                        icon = Res.drawable.ic_search,
                        contentDescription = "Search accounts",
                        onClick = {},
                    )
                }
            }

            hasContentDescription("Search accounts").assertIsDisplayed()
        }

    @Test
    fun secondaryButtonIsNotSelectedWhenInactive() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdIconButton(
                        icon = Res.drawable.ic_search,
                        contentDescription = "Torch",
                        onClick = {},
                        modifier = Modifier.testTag("button"),
                        size = FlatbirdIconButtonSize.Large,
                        variant = FlatbirdIconButtonVariant.Secondary,
                    )
                }
            }

            hasTestTag("button").assertIsNotSelected()
        }

    @Test
    fun secondaryButtonIsSelectedWhenActive() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdIconButton(
                        icon = Res.drawable.ic_search,
                        contentDescription = "Torch",
                        onClick = {},
                        modifier = Modifier.testTag("button"),
                        size = FlatbirdIconButtonSize.Large,
                        variant = FlatbirdIconButtonVariant.Secondary,
                        isActive = true,
                    )
                }
            }

            hasTestTag("button").assertIsSelected()
        }
}
