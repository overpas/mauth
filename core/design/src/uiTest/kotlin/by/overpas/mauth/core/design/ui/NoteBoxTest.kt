package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_lock
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class NoteBoxTest : ComposeUiTestBase() {

    @Test
    fun textIsDisplayed() =
        runUltronUiTest {
            with(NoteBoxPage) {
                setContent(icon = Res.drawable.ic_lock, text = "Imports happen on this phone.")

                assertTextEquals("Imports happen on this phone.")
            }
        }
}
