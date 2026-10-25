package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import com.atiurin.ultron.extensions.assertTextEquals
import org.jetbrains.compose.resources.DrawableResource

object NoteBoxPage {

    private val text = hasTestTag(DesignTestTags.NOTE_BOX_TEXT)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(
        icon: DrawableResource,
        text: String,
    ) {
        setContent {
            FlatbirdTheme {
                NoteBox(icon = icon, text = text, textTag = DesignTestTags.NOTE_BOX_TEXT)
            }
        }
    }

    fun assertTextEquals(expected: String) {
        text.assertTextEquals(expected)
    }
}
