package by.overpas.mauth.core.design.ui

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.withUseUnmergedTree
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class FlatbirdToastTest : ComposeUiTestBase() {

    @Test
    fun textIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdToast(text = "GitHub code copied")
                }
            }

            hasText("GitHub code copied").assertIsDisplayed()
        }

    @Test
    fun textIsDisplayedWithTheProgressIcon() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    FlatbirdToast(text = "Reading the image…", icon = FlatbirdToastIcon.Progress)
                }
            }

            hasText("Reading the image…").assertIsDisplayed()
        }

    @Test
    fun shownTagIsKeptWhileTheToastLeaves() =
        runUltronUiTest {
            var text by mutableStateOf<String?>("Account added")
            var icon by mutableStateOf(FlatbirdToastIcon.Check)
            var testTag by mutableStateOf("toast")
            setContent {
                FlatbirdTheme {
                    FlatbirdToast(text = text, icon = icon, testTag = testTag)
                }
            }
            mainClock.autoAdvance = false

            text = null
            icon = FlatbirdToastIcon.Progress
            testTag = "reading"
            mainClock.advanceTimeByFrame()
            mainClock.advanceTimeBy(30)

            hasTestTag("toast").assertIsDisplayed()
            hasTestTag("reading").assertDoesNotExist()
            hasTestTag(TOAST_PROGRESS_TAG).withUseUnmergedTree(true).assertDoesNotExist()
        }
}
