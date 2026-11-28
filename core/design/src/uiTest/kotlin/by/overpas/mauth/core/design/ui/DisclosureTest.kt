package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertMatches
import com.atiurin.ultron.extensions.click
import com.atiurin.ultron.extensions.collapse
import com.atiurin.ultron.extensions.expand
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class DisclosureTest : ComposeUiTestBase() {

    @Test
    fun titleAndSummaryAreDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    Disclosure(
                        title = "Additional properties",
                        summary = "TOTP",
                        isOpen = false,
                        onToggle = {},
                        headerTag = "header",
                        expandedDescription = "Expanded",
                        collapsedDescription = "Collapsed",
                    ) {
                        FlatbirdText(text = "Inside")
                    }
                }
            }

            hasText("Additional properties").assertIsDisplayed()
            hasText("TOTP").assertIsDisplayed()
        }

    @Test
    fun contentDoesNotExistWhenClosed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    Disclosure(
                        title = "Additional properties",
                        summary = "TOTP",
                        isOpen = false,
                        onToggle = {},
                        headerTag = "header",
                        expandedDescription = "Expanded",
                        collapsedDescription = "Collapsed",
                    ) {
                        FlatbirdText(text = "Inside")
                    }
                }
            }

            hasText("Inside").assertDoesNotExist()
        }

    @Test
    fun contentIsDisplayedWhenOpen() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    Disclosure(
                        title = "Additional properties",
                        summary = "TOTP",
                        isOpen = true,
                        onToggle = {},
                        headerTag = "header",
                        expandedDescription = "Expanded",
                        collapsedDescription = "Collapsed",
                    ) {
                        FlatbirdText(text = "Inside")
                    }
                }
            }

            hasText("Inside").assertIsDisplayed()
        }

    @Test
    fun headerClickIsReported() =
        runUltronUiTest {
            val toggles = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    Disclosure(
                        title = "Additional properties",
                        summary = "TOTP",
                        isOpen = false,
                        onToggle = { toggles += "toggle" },
                        headerTag = "header",
                        expandedDescription = "Expanded",
                        collapsedDescription = "Collapsed",
                    ) {
                        FlatbirdText(text = "Inside")
                    }
                }
            }

            hasTestTag("header").click()

            assertEquals(listOf("toggle"), toggles)
        }

    @Test
    fun openHeaderStateIsExpanded() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    Disclosure(
                        title = "Additional properties",
                        summary = "TOTP",
                        isOpen = true,
                        onToggle = {},
                        headerTag = "header",
                        expandedDescription = "Expanded",
                        collapsedDescription = "Collapsed",
                    ) {
                        FlatbirdText(text = "Inside")
                    }
                }
            }

            hasTestTag("header").assertMatches(hasStateDescription("Expanded"))
        }

    @Test
    fun closedHeaderStateIsCollapsed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    Disclosure(
                        title = "Additional properties",
                        summary = "TOTP",
                        isOpen = false,
                        onToggle = {},
                        headerTag = "header",
                        expandedDescription = "Expanded",
                        collapsedDescription = "Collapsed",
                    ) {
                        FlatbirdText(text = "Inside")
                    }
                }
            }

            hasTestTag("header").assertMatches(hasStateDescription("Collapsed"))
        }

    @Test
    fun expandActionIsReported() =
        runUltronUiTest {
            val toggles = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    Disclosure(
                        title = "Additional properties",
                        summary = "TOTP",
                        isOpen = false,
                        onToggle = { toggles += "toggle" },
                        headerTag = "header",
                        expandedDescription = "Expanded",
                        collapsedDescription = "Collapsed",
                    ) {
                        FlatbirdText(text = "Inside")
                    }
                }
            }

            hasTestTag("header").expand()

            assertEquals(listOf("toggle"), toggles)
        }

    @Test
    fun collapseActionIsReported() =
        runUltronUiTest {
            val toggles = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    Disclosure(
                        title = "Additional properties",
                        summary = "TOTP",
                        isOpen = true,
                        onToggle = { toggles += "toggle" },
                        headerTag = "header",
                        expandedDescription = "Expanded",
                        collapsedDescription = "Collapsed",
                    ) {
                        FlatbirdText(text = "Inside")
                    }
                }
            }

            hasTestTag("header").collapse()

            assertEquals(listOf("toggle"), toggles)
        }
}
