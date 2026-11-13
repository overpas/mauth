package by.overpas.mauth.core.design.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertTextEquals
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ScannerViewfinderTest : ComposeUiTestBase() {

    @Test
    fun hintIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme(darkTheme = true) {
                    ScannerViewfinder(
                        hint = "Point the camera at the QR code.",
                        hintTag = "hint",
                        feed = {},
                    )
                }
            }

            hasTestTag("hint").assertTextEquals("Point the camera at the QR code.")
        }

    @Test
    fun feedIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme(darkTheme = true) {
                    ScannerViewfinder(
                        hint = "Hint",
                        hintTag = "hint",
                        feed = { Box(modifier = Modifier.fillMaxSize().testTag("feed")) },
                    )
                }
            }

            hasTestTag("feed").assertIsDisplayed()
        }

    @Test
    fun topBarIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme(darkTheme = true) {
                    ScannerViewfinder(
                        hint = "Hint",
                        hintTag = "hint",
                        feed = {},
                        topBar = { FlatbirdText(text = "Top", modifier = Modifier.testTag("top")) },
                    )
                }
            }

            hasTestTag("top").assertIsDisplayed()
        }

    @Test
    fun bannerIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme(darkTheme = true) {
                    ScannerViewfinder(
                        hint = "Hint",
                        hintTag = "hint",
                        feed = {},
                        banner = {
                            FlatbirdText(
                                text = "Banner",
                                modifier = Modifier.testTag("banner"),
                            )
                        },
                    )
                }
            }

            hasTestTag("banner").assertIsDisplayed()
        }

    @Test
    fun bottomBarIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme(darkTheme = true) {
                    ScannerViewfinder(
                        hint = "Hint",
                        hintTag = "hint",
                        feed = {},
                        bottomBar = {
                            FlatbirdText(
                                text = "Bottom",
                                modifier = Modifier.testTag("bottom"),
                            )
                        },
                    )
                }
            }

            hasTestTag("bottom").assertIsDisplayed()
        }
}
