package by.overpas.mauth.core.design.ui

import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import com.atiurin.ultron.extensions.assertTextEquals
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class SingleLineTextTest : ComposeUiTestBase() {

    @Test
    fun testTextIsDisplayed() =
        runUltronUiTest {
            setContent {
                SingleLineText(
                    text = "note",
                    modifier = Modifier.testTag("text"),
                )
            }

            hasTestTag("text").assertTextEquals("note")
        }
}
