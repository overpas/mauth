package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class FlatbirdSpinnerTest : ComposeUiTestBase() {

    @Test
    fun spinnerStaysStillWithReducedMotion() =
        runUltronUiTest {
            with(FlatbirdSpinnerPage) {
                setContent(isReduced = true)

                waitForATurnPart()

                assertTurnIsAtStart()
            }
        }

    @Test
    fun spinnerTurnsWithoutReducedMotion() =
        runUltronUiTest {
            with(FlatbirdSpinnerPage) {
                setContent(isReduced = false)

                waitForATurnPart()

                assertTurnLeftTheStart()
            }
        }
}
