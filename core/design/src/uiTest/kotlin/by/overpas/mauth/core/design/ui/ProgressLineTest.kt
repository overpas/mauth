package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ProgressLineTest : ComposeUiTestBase() {

    @Test
    fun descriptionIsExposed() =
        runUltronUiTest {
            with(ProgressLinePage) {
                setContent(fraction = 0.5f, description = "Code 3 of 6")

                assertDescriptionIsDisplayed("Code 3 of 6")
            }
        }

    @Test
    fun fractionIsExposed() =
        runUltronUiTest {
            with(ProgressLinePage) {
                setContent(fraction = 0.5f, description = "Code 3 of 6")

                assertProgressEquals(0.5f)
            }
        }
}
