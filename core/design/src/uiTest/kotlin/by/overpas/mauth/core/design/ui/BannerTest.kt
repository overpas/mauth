package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertTextEquals
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class BannerTest : ComposeUiTestBase() {

    @Test
    fun titleAndMessageAreDisplayedAsOneText() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    Banner(
                        title = "This QR code is not for an account.",
                        message = "Scan the code on the two-factor page of the site.",
                        tone = BannerTone.Warning,
                        toneDescription = "Warning",
                        textTag = "text",
                    )
                }
            }

            hasTestTag("text").assertTextEquals(
                "This QR code is not for an account. Scan the code on the two-factor page of the " +
                    "site.",
            )
        }

    @Test
    fun warningToneIsExposedToScreenReaders() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    Banner(
                        title = "Title.",
                        message = "Message.",
                        tone = BannerTone.Warning,
                        toneDescription = "Warning",
                        textTag = "text",
                    )
                }
            }

            hasContentDescription("Warning").assertIsDisplayed()
        }

    @Test
    fun infoToneIsExposedToScreenReaders() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    Banner(
                        title = "Title.",
                        message = "Message.",
                        tone = BannerTone.Info,
                        toneDescription = "Info",
                        textTag = "text",
                    )
                }
            }

            hasContentDescription("Info").assertIsDisplayed()
        }
}
