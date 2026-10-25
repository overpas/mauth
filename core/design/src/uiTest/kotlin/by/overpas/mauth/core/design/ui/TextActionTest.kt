package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class TextActionTest : ComposeUiTestBase() {

    @Test
    fun clickIsReported() =
        runUltronUiTest {
            with(TextActionPage) {
                val clicks = mutableListOf<String>()
                setContent(text = "Tick all", onClick = { clicks += "tick" })

                clickAction()

                assertEquals(listOf("tick"), clicks)
            }
        }
}
