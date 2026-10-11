package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasStateDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertContentDescriptionEquals
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertIsSelected
import com.atiurin.ultron.extensions.assertMatches
import com.atiurin.ultron.extensions.click
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FlatbirdSelectTest : ComposeUiTestBase() {

    @Test
    fun selectedValueIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdSelect(
                        options = listOf(5, 6, 7),
                        selected = 6,
                        onSelect = {},
                        label = "Digits",
                        optionText = { option -> option.toString() },
                        fieldTag = "field",
                        optionTag = { option -> "option-$option" },
                    )
                }
            }

            hasText("6").assertIsDisplayed()
        }

    @Test
    fun optionsAreNotDisplayedBeforeTheFieldIsClicked() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdSelect(
                        options = listOf(5, 6, 7),
                        selected = 6,
                        onSelect = {},
                        label = "Digits",
                        optionText = { option -> option.toString() },
                        fieldTag = "field",
                        optionTag = { option -> "option-$option" },
                    )
                }
            }

            hasTestTag("option-7").assertDoesNotExist()
        }

    @Test
    fun optionsAreDisplayedWhenTheFieldIsClicked() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdSelect(
                        options = listOf(5, 6, 7),
                        selected = 6,
                        onSelect = {},
                        label = "Digits",
                        optionText = { option -> option.toString() },
                        fieldTag = "field",
                        optionTag = { option -> "option-$option" },
                    )
                }
            }

            hasTestTag("field").click()

            hasTestTag("option-7").assertIsDisplayed()
        }

    @Test
    fun chosenOptionIsReported() =
        runUltronUiTest {
            val selections = mutableListOf<Int>()
            setContent {
                FlatbirdTheme {
                    FlatbirdSelect(
                        options = listOf(5, 6, 7),
                        selected = 6,
                        onSelect = { selections += it },
                        label = "Digits",
                        optionText = { option -> option.toString() },
                        fieldTag = "field",
                        optionTag = { option -> "option-$option" },
                    )
                }
            }

            hasTestTag("field").click()
            hasTestTag("option-7").click()

            assertEquals(listOf(7), selections)
        }

    @Test
    fun optionsAreClosedAfterAnOptionIsChosen() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdSelect(
                        options = listOf(5, 6, 7),
                        selected = 6,
                        onSelect = {},
                        label = "Digits",
                        optionText = { option -> option.toString() },
                        fieldTag = "field",
                        optionTag = { option -> "option-$option" },
                    )
                }
            }

            hasTestTag("field").click()
            hasTestTag("option-7").click()

            hasTestTag("option-5").assertDoesNotExist()
        }

    @Test
    fun fieldIsDescribedByItsLabel() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdSelect(
                        options = listOf(5, 6, 7),
                        selected = 6,
                        onSelect = {},
                        label = "Digits",
                        optionText = { option -> option.toString() },
                        fieldTag = "field",
                        optionTag = { option -> "option-$option" },
                    )
                }
            }

            hasTestTag("field").assertContentDescriptionEquals("Digits")
        }

    @Test
    fun fieldStateIsTheSelectedValue() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdSelect(
                        options = listOf(5, 6, 7),
                        selected = 6,
                        onSelect = {},
                        label = "Digits",
                        optionText = { option -> option.toString() },
                        fieldTag = "field",
                        optionTag = { option -> "option-$option" },
                    )
                }
            }

            hasTestTag("field").assertMatches(hasStateDescription("6"))
        }

    @Test
    fun selectedOptionIsSelected() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdSelect(
                        options = listOf(5, 6, 7),
                        selected = 6,
                        onSelect = {},
                        label = "Digits",
                        optionText = { option -> option.toString() },
                        fieldTag = "field",
                        optionTag = { option -> "option-$option" },
                    )
                }
            }

            hasTestTag("field").click()

            hasTestTag("option-6").assertIsSelected()
        }
}
