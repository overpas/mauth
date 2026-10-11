package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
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
                        title = "Couldn't save this account",
                        body = "Two fields need fixing.",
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
                        title = "Couldn't save this account",
                        body = "Two fields need fixing.",
                        titleTag = "title",
                        bodyTag = "body",
                    )
                }
            }

            hasTestTag("body").assertTextEquals("Two fields need fixing.")
        }
}
