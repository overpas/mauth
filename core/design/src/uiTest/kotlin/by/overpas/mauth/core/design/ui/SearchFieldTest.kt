package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.click
import com.atiurin.ultron.extensions.replaceText
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SearchFieldTest : ComposeUiTestBase() {

    @Test
    fun typedTextIsReported() =
        runUltronUiTest {
            val reported = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    SearchField(
                        value = "seed",
                        onValueChange = { reported += it },
                        onClear = {},
                        placeholder = "Search accounts",
                        clearDescription = "Clear search",
                        fieldTag = "field",
                        clearTag = "clear",
                    )
                }
            }

            hasTestTag("field").replaceText("git")

            assertEquals(listOf("git"), reported)
        }

    @Test
    fun clearButtonIsDisplayedWithText() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    SearchField(
                        value = "git",
                        onValueChange = {},
                        onClear = {},
                        placeholder = "Search accounts",
                        clearDescription = "Clear search",
                        fieldTag = "field",
                        clearTag = "clear",
                    )
                }
            }

            hasTestTag("clear").assertIsDisplayed()
        }

    @Test
    fun clearButtonDoesNotExistWithoutText() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    SearchField(
                        value = "",
                        onValueChange = {},
                        onClear = {},
                        placeholder = "Search accounts",
                        clearDescription = "Clear search",
                        fieldTag = "field",
                        clearTag = "clear",
                    )
                }
            }

            hasTestTag("clear").assertDoesNotExist()
        }

    @Test
    fun clearButtonClickIsReported() =
        runUltronUiTest {
            val clears = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    SearchField(
                        value = "git",
                        onValueChange = {},
                        onClear = { clears += "clear" },
                        placeholder = "Search accounts",
                        clearDescription = "Clear search",
                        fieldTag = "field",
                        clearTag = "clear",
                    )
                }
            }

            hasTestTag("clear").click()

            assertEquals(listOf("clear"), clears)
        }
}
