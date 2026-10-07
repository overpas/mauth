package by.overpas.mauth.core.design.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FlatbirdThemeTest : ComposeUiTestBase() {

    @Test
    fun darkThemeProvidesTheNightInkColor() =
        runUltronUiTest {
            val inks = mutableListOf<Color>()

            setContent {
                FlatbirdTheme(darkTheme = true) {
                    inks += FlatbirdTheme.colors.ink
                }
            }

            assertEquals(Color(0xFFEFE6D6), inks.last())
        }

    @Test
    fun lightThemeProvidesThePaperSurfaceColor() =
        runUltronUiTest {
            val surfaces = mutableListOf<Color>()

            setContent {
                FlatbirdTheme(darkTheme = false) {
                    surfaces += FlatbirdTheme.colors.surface
                }
            }

            assertEquals(Color(0xFFF2E9DA), surfaces.last())
        }
}
