package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.unit.dp
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_search
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.click
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class CollapsingTitleScaffoldTest : ComposeUiTestBase() {

    @Test
    fun barDoesNotExistAtTheTop() =
        runUltronUiTest {
            val scrollState = ScrollState(initial = 0)
            setContent {
                FlatbirdTheme {
                    CollapsingTitleScaffold(
                        title = "Accounts",
                        scrollState = scrollState,
                        barTag = "bar",
                    ) {
                        Spacer(modifier = Modifier.height(3000.dp))
                    }
                }
            }

            hasTestTag("bar").assertDoesNotExist()
        }

    @Test
    fun barIsDisplayedAfterTheTitleScrolledAway() =
        runUltronUiTest {
            val scrollState = ScrollState(initial = 1000)
            setContent {
                FlatbirdTheme {
                    CollapsingTitleScaffold(
                        title = "Accounts",
                        scrollState = scrollState,
                        barTag = "bar",
                    ) {
                        Spacer(modifier = Modifier.height(3000.dp))
                    }
                }
            }

            hasTestTag("bar").assertIsDisplayed()
        }

    @Test
    fun actionClickIsReported() =
        runUltronUiTest {
            val clicks = mutableListOf<String>()
            val scrollState = ScrollState(initial = 1000)
            setContent {
                FlatbirdTheme {
                    CollapsingTitleScaffold(
                        title = "Accounts",
                        scrollState = scrollState,
                        barTag = "bar",
                        action = {
                            FlatbirdIconButton(
                                icon = Res.drawable.ic_search,
                                contentDescription = "Search accounts",
                                onClick = { clicks += "search" },
                                modifier = Modifier.testTag("action"),
                            )
                        },
                    ) {
                        Spacer(modifier = Modifier.height(3000.dp))
                    }
                }
            }
            hasTestTag("action").click()

            assertEquals(listOf("search"), clicks)
        }

    @Test
    fun titleActionClickIsReported() =
        runUltronUiTest {
            val clicks = mutableListOf<String>()
            val scrollState = ScrollState(initial = 0)
            setContent {
                FlatbirdTheme {
                    CollapsingTitleScaffold(
                        title = "Accounts",
                        scrollState = scrollState,
                        barTag = "bar",
                        titleAction = {
                            FlatbirdIconButton(
                                icon = Res.drawable.ic_search,
                                contentDescription = "More",
                                onClick = { clicks += "more" },
                                modifier = Modifier.testTag("title-action"),
                            )
                        },
                    ) {
                        Spacer(modifier = Modifier.height(3000.dp))
                    }
                }
            }
            hasTestTag("title-action").click()

            assertEquals(listOf("more"), clicks)
        }
}
