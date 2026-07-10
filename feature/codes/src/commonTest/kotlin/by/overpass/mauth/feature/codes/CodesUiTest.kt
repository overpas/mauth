package by.overpass.mauth.feature.codes

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import by.overpass.mauth.feature.codes.test.ComposeUiTestBase
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class CodesUiTest : ComposeUiTestBase() {

    private val component = DefaultCodesComponent()

    @Test
    fun test123456codeIsDisplayed() = runComposeUiTest {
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
