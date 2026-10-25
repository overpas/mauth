package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class CodeProgressTest : ComposeUiTestBase() {

    @Test
    fun descriptionIsExposed() =
        runUltronUiTest {
            with(CodeProgressPage) {
                setContent(marks = listOf(true, true, false), description = "2 of 3 codes read")

                assertDescriptionIsDisplayed("2 of 3 codes read")
            }
        }

    @Test
    fun everyCodeHasAMark() =
        runUltronUiTest {
            with(CodeProgressPage) {
                setContent(marks = listOf(true, true, false), description = "2 of 3 codes read")

                assertMarkIsDisplayed(2)
            }
        }
}
