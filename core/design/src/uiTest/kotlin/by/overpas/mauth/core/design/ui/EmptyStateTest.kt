package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_key
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertIsDisplayed
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class EmptyStateTest : ComposeUiTestBase() {

    @Test
    fun titleIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    EmptyState(
                        title = "No accounts yet",
                        description = "Add one.",
                        icon = Res.drawable.ic_key,
                    )
                }
            }

            hasText("No accounts yet").assertIsDisplayed()
        }

    @Test
    fun actionIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    EmptyState(
                        title = "No accounts match",
                        description = "Search looks at the site.",
                        icon = Res.drawable.ic_key,
                        content = {
                            FlatbirdButton(text = "Clear search", onClick = {})
                        },
                    )
                }
            }

            hasText("Clear search").assertIsDisplayed()
        }
}
