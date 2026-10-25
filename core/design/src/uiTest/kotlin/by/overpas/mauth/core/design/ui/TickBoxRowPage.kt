package by.overpas.mauth.core.design.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.isOff
import androidx.compose.ui.test.isOn
import androidx.compose.ui.test.isToggleable
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import com.atiurin.ultron.extensions.assertMatches
import com.atiurin.ultron.extensions.click

private const val ROW_TAG = "tick-box-row"

object TickBoxRowPage {

    private val row = hasTestTag(ROW_TAG)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(
        isChecked: Boolean?,
        text: String,
        onClick: () -> Unit,
    ) {
        setContent {
            FlatbirdTheme {
                TickBoxRow(
                    isChecked = isChecked,
                    onClick = onClick,
                    modifier = Modifier.testTag(ROW_TAG),
                ) {
                    FlatbirdText(text = text)
                }
            }
        }
    }

    fun clickRow() {
        row.click()
    }

    fun assertRowIsOn() {
        row.assertMatches(isOn())
    }

    fun assertRowIsOff() {
        row.assertMatches(isOff())
    }

    fun assertRowIsNotToggleable() {
        row.assertMatches(!isToggleable())
    }
}
