package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_lock
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertTextEquals
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class NoteBoxTest : ComposeUiTestBase() {

    @Test
    fun textIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    NoteBox(icon = Res.drawable.ic_lock, text = "Imports happen on this phone.", textTag = "note")
                }
            }

            hasTestTag("note").assertTextEquals("Imports happen on this phone.")
        }
}
