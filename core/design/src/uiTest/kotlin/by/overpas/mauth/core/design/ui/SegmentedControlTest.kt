package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import by.overpas.mauth.core.design.theme.Dimens
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertHeightIsEqualTo
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertMatches
import com.atiurin.ultron.extensions.click
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class SegmentedControlTest : ComposeUiTestBase() {

    @Test
    fun optionsAndHintAreDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    SegmentedControl(
                        options = listOf("TOTP", "HOTP"),
                        selected = "TOTP",
                        onSelect = {},
                        label = "Type",
                        optionText = { option -> option },
                        optionTag = { option -> "option-$option" },
                        hint = "Time-based.",
                    )
                }
            }

            hasText("HOTP").assertIsDisplayed()
            hasText("Time-based.").assertIsDisplayed()
        }

    @Test
    fun selectedOptionIsSelected() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    SegmentedControl(
                        options = listOf("TOTP", "HOTP"),
                        selected = "HOTP",
                        onSelect = {},
                        label = "Type",
                        optionText = { option -> option },
                        optionTag = { option -> "option-$option" },
                    )
                }
            }

            hasTestTag("option-HOTP").assertMatches(isSelected())
        }

    @Test
    fun optionClickIsReported() =
        runUltronUiTest {
            val selections = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    SegmentedControl(
                        options = listOf("TOTP", "HOTP"),
                        selected = "TOTP",
                        onSelect = { selections += it },
                        label = "Type",
                        optionText = { option -> option },
                        optionTag = { option -> "option-$option" },
                    )
                }
            }

            hasTestTag("option-HOTP").click()

            assertEquals(listOf("HOTP"), selections)
        }

    @Test
    fun groupIsDescribedByItsLabel() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    SegmentedControl(
                        options = listOf("TOTP", "HOTP"),
                        selected = "TOTP",
                        onSelect = {},
                        label = "Type",
                        optionText = { option -> option },
                        optionTag = { option -> "option-$option" },
                    )
                }
            }

            hasContentDescription("Type").assertIsDisplayed()
        }

    @Test
    fun segmentIsTouchSizeHigh() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    SegmentedControl(
                        options = listOf("TOTP", "HOTP"),
                        selected = "TOTP",
                        onSelect = {},
                        label = "Type",
                        optionText = { option -> option },
                        optionTag = { option -> "option-$option" },
                    )
                }
            }

            hasTestTag("option-TOTP").assertHeightIsEqualTo(Dimens.touch)
        }
}
