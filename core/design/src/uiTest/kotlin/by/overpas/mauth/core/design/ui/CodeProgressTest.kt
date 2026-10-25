package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertIsDisplayed
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class CodeProgressTest : ComposeUiTestBase() {

    @Test
    fun descriptionIsExposed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    CodeProgress(
                        marks = listOf(true, true, false),
                        description = "2 of 3 codes read",
                        markTag = { index -> "mark-$index" },
                    )
                }
            }

            hasContentDescription("2 of 3 codes read").assertIsDisplayed()
        }

    @Test
    fun everyCodeHasAMark() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    CodeProgress(
                        marks = listOf(true, true, false),
                        description = "2 of 3 codes read",
                        markTag = { index -> "mark-$index" },
                    )
                }
            }

            hasTestTag("mark-2").assertIsDisplayed()
        }
}
