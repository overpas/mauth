package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import com.atiurin.ultron.extensions.assertTextEquals
import org.jetbrains.compose.resources.DrawableResource

private const val TEXT_TAG = "note-box-text"

object NoteBoxPage {

    private val text = hasTestTag(TEXT_TAG)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(
        icon: DrawableResource,
        text: String,
    ) {
        setContent {
            FlatbirdTheme {
                NoteBox(icon = icon, text = text, textTag = TEXT_TAG)
            }
        }
    }

    fun assertTextEquals(expected: String) {
        text.assertTextEquals(expected)
    }
}
