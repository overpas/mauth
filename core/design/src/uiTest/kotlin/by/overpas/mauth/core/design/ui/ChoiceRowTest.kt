package by.overpas.mauth.core.design.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import by.overpas.mauth.core.design.Res
import by.overpas.mauth.core.design.ic_qr_code
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertTextContains
import com.atiurin.ultron.extensions.click
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class ChoiceRowTest : ComposeUiTestBase() {

    @Test
    fun clickIsReported() =
        runUltronUiTest {
            val clicks = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    ChoiceRow(
                        icon = Res.drawable.ic_qr_code,
                        title = "Transfer codes",
                        description = "QR codes",
                        modifier = Modifier.testTag("row"),
                        onClick = { clicks += "row" },
                    ) {
                        FlatbirdText(text = "Trailing")
                    }
                }
            }

            hasTestTag("row").click()

            assertEquals(listOf("row"), clicks)
        }

    @Test
    fun titleAndDescriptionAreDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    ChoiceRow(
                        icon = Res.drawable.ic_qr_code,
                        title = "Transfer codes",
                        description = "QR codes",
                        modifier = Modifier.testTag("row"),
                        onClick = {},
                    ) {
                        FlatbirdText(text = "Trailing")
                    }
                }
            }

            hasTestTag("row").assertTextContains("QR codes")
        }

    @Test
    fun rowWithoutClickShowsItsTrailingContent() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    ChoiceRow(
                        icon = Res.drawable.ic_qr_code,
                        title = "A file of accounts",
                        description = null,
                    ) {
                        FlatbirdText(text = "Coming later")
                    }
                }
            }

            hasText("Coming later").assertIsDisplayed()
        }
}
