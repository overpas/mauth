package by.overpas.mauth.codes

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class CodesUiTest {

    private val component = DefaultCodesComponent()

    @Test
    fun `123456 code is displayed`() = runComposeUiTest {
        with(
            receiver = CodesPage(
                composeUiTest = this,
                component = component,
            ),
        ) {
            setContent()

            assertDisplayedCodeEquals("123456")
        }
    }
}
