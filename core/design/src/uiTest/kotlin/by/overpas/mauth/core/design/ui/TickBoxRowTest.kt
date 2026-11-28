package by.overpas.mauth.core.design.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import com.atiurin.ultron.core.compose.runUltronUiTest
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class TickBoxRowTest : ComposeUiTestBase() {

    @Test
    fun checkedRowIsExposedAsOn() =
        runUltronUiTest {
            with(TickBoxRowPage) {
                setContent(isChecked = true, text = "GitHub", onClick = {})

                assertRowIsOn()
            }
        }

    @Test
    fun uncheckedRowIsExposedAsOff() =
        runUltronUiTest {
            with(TickBoxRowPage) {
                setContent(isChecked = false, text = "GitHub", onClick = {})

                assertRowIsOff()
            }
        }

    @Test
    fun clickIsReported() =
        runUltronUiTest {
            with(TickBoxRowPage) {
                val clicks = mutableListOf<String>()
                setContent(isChecked = false, text = "GitHub", onClick = { clicks += "click" })

                clickRow()

                assertEquals(listOf("click"), clicks)
            }
        }

    @Test
    fun rowWithoutTickBoxIsNotExposedAsToggleable() =
        runUltronUiTest {
            with(TickBoxRowPage) {
                setContent(isChecked = null, text = "GitHub", onClick = {})

                assertRowIsNotToggleable()
            }
        }
}
