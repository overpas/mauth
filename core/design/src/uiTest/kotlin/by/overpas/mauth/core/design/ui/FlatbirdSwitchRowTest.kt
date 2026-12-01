package by.overpas.mauth.core.design.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isOff
import androidx.compose.ui.test.isOn
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertMatches
import com.atiurin.ultron.extensions.click
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class FlatbirdSwitchRowTest : ComposeUiTestBase() {

    @Test
    fun titleIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdSwitchRow(
                        title = "Sync",
                        isChecked = false,
                        onCheckedChange = {},
                        switchTag = "switch",
                    )
                }
            }

            hasText("Sync").assertIsDisplayed()
        }

    @Test
    fun uncheckedRowIsOff() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdSwitchRow(
                        title = "Sync",
                        isChecked = false,
                        onCheckedChange = {},
                        switchTag = "switch",
                    )
                }
            }

            hasTestTag("switch").assertMatches(isOff())
        }

    @Test
    fun checkedRowIsOn() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdSwitchRow(
                        title = "Sync",
                        isChecked = true,
                        onCheckedChange = {},
                        switchTag = "switch",
                    )
                }
            }

            hasTestTag("switch").assertMatches(isOn())
        }

    @Test
    fun clickReportsTheOppositeValue() =
        runUltronUiTest {
            var isChecked by mutableStateOf(false)
            setContent {
                FlatbirdTheme {
                    FlatbirdSwitchRow(
                        title = "Sync",
                        isChecked = isChecked,
                        onCheckedChange = { isChecked = it },
                        switchTag = "switch",
                    )
                }
            }

            hasTestTag("switch").click()

            hasTestTag("switch").assertMatches(isOn())
        }

    @Test
    fun disabledRowIgnoresClick() =
        runUltronUiTest {
            var isChecked by mutableStateOf(false)
            setContent {
                FlatbirdTheme {
                    FlatbirdSwitchRow(
                        title = "Sync",
                        isChecked = isChecked,
                        onCheckedChange = { isChecked = it },
                        switchTag = "switch",
                        isEnabled = false,
                    )
                }
            }

            hasTestTag("switch").click()

            hasTestTag("switch").assertMatches(isOff())
        }
}
