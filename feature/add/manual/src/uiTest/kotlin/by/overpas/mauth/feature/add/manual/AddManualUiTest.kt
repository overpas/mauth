package by.overpas.mauth.feature.add.manual

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class AddManualUiTest : ComposeUiTestBase() {

    @Test
    fun testAddManualContentIsDisplayed() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
            ),
        ) {
            setContent()

            assertAddManualRootContainerIsDisplayed()
        }
    }

    @Test
    fun testMainFieldsDisplayed() = runComposeUiTest {
        with(
            receiver = AddManualPage(
                composeUiTest = this,
            ),
        ) {
            setContent()

            assertNameFieldIsDisplayed()
            assertIssuerFieldIsDisplayed()
            assertSecretFieldIsDisplayed()
        }
    }
}
