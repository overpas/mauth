package by.overpas.mauth.core.design.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import com.atiurin.ultron.extensions.click

private const val ACTION_TAG = "text-action"

object TextActionPage {

    private val action = hasTestTag(ACTION_TAG)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(
        text: String,
        onClick: () -> Unit,
    ) {
        setContent {
            FlatbirdTheme {
                TextAction(text = text, onClick = onClick, modifier = Modifier.testTag(ACTION_TAG))
            }
        }
    }

    fun clickAction() {
        action.click()
    }
}
