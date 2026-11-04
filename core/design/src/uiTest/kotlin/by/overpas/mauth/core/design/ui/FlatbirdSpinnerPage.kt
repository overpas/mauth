package by.overpas.mauth.core.design.ui

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.onNodeWithTag
import by.overpas.mauth.core.design.theme.DefaultFlatbirdMotion
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.design.theme.LocalFlatbirdMotion

@OptIn(ExperimentalTestApi::class)
object FlatbirdSpinnerPage {

    private const val SPINNER = "spinner"
    private const val START_MILLIS = 100L
    private const val TURN_PART_MILLIS = 200L

    fun ComposeUiTest.setContent(isReduced: Boolean) {
        mainClock.autoAdvance = false
        setContent {
            FlatbirdTheme {
                CompositionLocalProvider(
                    LocalFlatbirdMotion provides DefaultFlatbirdMotion.copy(isReduced = isReduced),
                ) {
                    FlatbirdSpinner(modifier = Modifier.testTag(SPINNER))
                }
            }
        }
    }

    fun ComposeUiTest.isSameAfterATurnPart(): Boolean {
        mainClock.advanceTimeBy(START_MILLIS)
        val before = onNodeWithTag(SPINNER).captureToImage().pixels()
        mainClock.advanceTimeBy(TURN_PART_MILLIS)
        val after = onNodeWithTag(SPINNER).captureToImage().pixels()
        return before == after
    }

    private fun ImageBitmap.pixels(): List<Int> =
        toPixelMap().buffer.toList()
}
