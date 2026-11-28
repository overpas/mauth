package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import by.overpas.mauth.core.design.theme.DefaultFlatbirdMotion
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.theme.LocalFlatbirdMotion
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertTextEquals

@OptIn(ExperimentalTestApi::class)
object FlatbirdSpinnerPage {

    private const val TURN = "turn"
    private const val START_TURN = "0.0"
    private const val TURN_PART_MILLIS = 300L

    private val turn = hasTestTag(TURN)

    fun ComposeUiTest.setContent(isReduced: Boolean) {
        mainClock.autoAdvance = false
        setContent {
            FlatbirdTheme {
                CompositionLocalProvider(
                    LocalFlatbirdMotion provides DefaultFlatbirdMotion.copy(isReduced = isReduced),
                ) {
                    val spinnerTurn = rememberSpinnerTurn()
                    BasicText(
                        text = spinnerTurn.value.toString(),
                        modifier = Modifier.testTag(TURN),
                    )
                }
            }
        }
    }

    fun ComposeUiTest.waitForATurnPart() {
        mainClock.advanceTimeBy(TURN_PART_MILLIS)
    }

    fun assertTurnIsAtStart() {
        turn.assertTextEquals(START_TURN)
    }

    fun assertTurnLeftTheStart() {
        hasText(START_TURN).assertDoesNotExist()
    }
}
