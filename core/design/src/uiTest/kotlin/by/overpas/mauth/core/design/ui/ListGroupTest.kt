package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasText
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertIsDisplayed
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class ListGroupTest : ComposeUiTestBase() {

    @Test
    fun everyItemIsDisplayed() =
        runUltronUiTest {
            setContent {
                FlatbirdTheme {
                    ListGroup(items = listOf("GitHub", "Google"), itemKey = { it }) { item ->
                        FlatbirdText(text = item)
                    }
                }
            }

            hasText("Google").assertIsDisplayed()
        }
}
