package by.overpas.mauth.core.design.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class FlatbirdMaterialThemeTest : ComposeUiTestBase() {

    @Test
    fun darkThemeGivesMaterialScreensTheNightBackground() =
        runUltronUiTest {
            val backgrounds = mutableListOf<Color>()

            setContent {
                FlatbirdTheme(darkTheme = true) {
                    FlatbirdMaterialTheme {
                        backgrounds += MaterialTheme.colorScheme.background
                    }
                }
            }

            assertEquals(Color(0xFF1B1914), backgrounds.last())
        }

    @Test
    fun lightThemeGivesMaterialScreensThePaperBackground() =
        runUltronUiTest {
            val backgrounds = mutableListOf<Color>()

            setContent {
                FlatbirdTheme(darkTheme = false) {
                    FlatbirdMaterialTheme {
                        backgrounds += MaterialTheme.colorScheme.background
                    }
                }
            }

            assertEquals(Color(0xFFF2E9DA), backgrounds.last())
        }
}
