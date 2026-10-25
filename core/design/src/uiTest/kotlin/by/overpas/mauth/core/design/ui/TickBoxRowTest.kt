package by.overpas.mauth.core.design.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isOff
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.isToggleable
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertMatches
import com.atiurin.ultron.extensions.click
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class TickBoxRowTest : ComposeUiTestBase() {

    @Test
    fun checkedRowIsExposedAsOn() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    TickBoxRow(isChecked = true, onClick = {}, modifier = Modifier.testTag("row")) {
                        FlatbirdText(text = "GitHub")
                    }
                }
            }

            hasTestTag("row").assertMatches(isOn())
        }

    @Test
    fun uncheckedRowIsExposedAsOff() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    TickBoxRow(isChecked = false, onClick = {}, modifier = Modifier.testTag("row")) {
                        FlatbirdText(text = "GitHub")
                    }
                }
            }

            hasTestTag("row").assertMatches(isOff())
        }

    @Test
    fun clickIsReported() =
        runUltronUiTest {
            val clicks = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    TickBoxRow(
                        isChecked = false,
                        onClick = { clicks += "click" },
                        modifier = Modifier.testTag("row"),
                    ) {
                        FlatbirdText(text = "GitHub")
                    }
                }
            }

            hasTestTag("row").click()

            assertEquals(listOf("click"), clicks)
        }

    @Test
    fun rowWithoutTickBoxIsNotExposedAsToggleable() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    TickBoxRow(isChecked = null, onClick = {}, modifier = Modifier.testTag("row")) {
                        FlatbirdText(text = "GitHub")
                    }
                }
            }

            hasTestTag("row").assertMatches(!isToggleable())
        }
}
