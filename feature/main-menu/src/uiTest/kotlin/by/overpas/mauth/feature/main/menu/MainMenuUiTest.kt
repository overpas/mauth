package by.overpas.mauth.feature.main.menu

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.v2.runComposeUiTest
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import kotlin.test.Test

@OptIn(ExperimentalTestApi::class)
class MainMenuUiTest : ComposeUiTestBase() {

    @Test
    fun testMainMenuContentIsDisplayed() = runComposeUiTest {
        with(
            receiver = MainMenuPage(
                composeUiTest = this,
            ),
        ) {
            setContent()

            assertMainMenuRootContainerIsDisplayed()
        }
    }

    @Test
    fun testAddButtonIsDisplayed() = runComposeUiTest {
        with(
            receiver = MainMenuPage(
                composeUiTest = this,
            ),
        ) {
            setContent()

            assertAddButtonIsDisplayed()
        }
    }
}
