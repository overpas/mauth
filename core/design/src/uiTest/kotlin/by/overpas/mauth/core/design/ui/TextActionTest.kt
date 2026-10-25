package by.overpas.mauth.core.design.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.click
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class TextActionTest : ComposeUiTestBase() {

    @Test
    fun clickIsReported() =
        runUltronUiTest {
            val clicks = mutableListOf<String>()
            setContent {
                FlatbirdTheme {
                    TextAction(text = "Tick all", onClick = { clicks += "tick" }, modifier = Modifier.testTag("action"))
                }
            }

            hasTestTag("action").click()

            assertEquals(listOf("tick"), clicks)
        }
}
