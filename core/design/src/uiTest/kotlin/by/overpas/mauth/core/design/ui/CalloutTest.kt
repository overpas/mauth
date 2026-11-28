package by.overpas.mauth.core.design.ui

import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertTextEquals
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class CalloutTest : ComposeUiTestBase() {

    @Test
    fun titleIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    Callout(
                        isVisible = true,
                        title = "Couldn't save this account",
                        body = "Two fields need fixing.",
                        toneDescription = "Error",
                        titleTag = "title",
                        bodyTag = "body",
                    )
                }
            }

            hasTestTag("title").assertTextEquals("Couldn't save this account")
        }

    @Test
    fun bodyIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    Callout(
                        isVisible = true,
                        title = "Couldn't save this account",
                        body = "Two fields need fixing.",
                        toneDescription = "Error",
                        titleTag = "title",
                        bodyTag = "body",
                    )
                }
            }

            hasTestTag("body").assertTextEquals("Two fields need fixing.")
        }

    @Test
    fun toneWordIsExposedToScreenReaders() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    Callout(
                        isVisible = true,
                        title = "Couldn't save this account",
                        body = "Two fields need fixing.",
                        toneDescription = "Error",
                        titleTag = "title",
                        bodyTag = "body",
                    )
                }
            }

            hasContentDescription("Error").assertIsDisplayed()
        }

    @Test
    fun calloutDoesNotExistWhenHidden() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    Callout(
                        isVisible = false,
                        title = "Couldn't save this account",
                        body = "Two fields need fixing.",
                        toneDescription = "Error",
                        titleTag = "title",
                        bodyTag = "body",
                    )
                }
            }

            hasTestTag("title").assertDoesNotExist()
        }

    @Test
    fun calloutStaysDisplayedWhileItLeaves() =
        runUltronUiTest {
            val visibility = mutableStateOf(true)
            setContent {
                FlatbirdTheme {
                    Callout(
                        isVisible = visibility.value,
                        title = "Couldn't save this account",
                        body = "Two fields need fixing.",
                        toneDescription = "Error",
                        titleTag = "title",
                        bodyTag = "body",
                    )
                }
            }
            mainClock.autoAdvance = false

            visibility.value = false
            mainClock.advanceTimeBy(DURATION_BASE_MILLIS / 2)

            hasTestTag("title").assertIsDisplayed()
        }

    @Test
    fun calloutDoesNotExistAfterItLeaves() =
        runUltronUiTest {
            val visibility = mutableStateOf(true)
            setContent {
                FlatbirdTheme {
                    Callout(
                        isVisible = visibility.value,
                        title = "Couldn't save this account",
                        body = "Two fields need fixing.",
                        toneDescription = "Error",
                        titleTag = "title",
                        bodyTag = "body",
                    )
                }
            }

            visibility.value = false

            hasTestTag("title").assertDoesNotExist()
        }

    private companion object {

        const val DURATION_BASE_MILLIS = 200L
    }
}
