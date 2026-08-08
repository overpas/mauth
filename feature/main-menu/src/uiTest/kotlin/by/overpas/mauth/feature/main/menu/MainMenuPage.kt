package by.overpas.mauth.feature.main.menu

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick

@OptIn(ExperimentalTestApi::class)
class MainMenuPage(
    private val composeUiTest: ComposeUiTest,
    private val component: MainMenuComponent,
) {

    fun setContent() = with(composeUiTest) {
        setContent {
            MainMenuUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun clickAddButton() = with(composeUiTest) {
        onNodeWithTag("main-menu-add-button")
            .performClick()
    }

    fun assertMainMenuRootContainerIsDisplayed() = with(composeUiTest) {
        onNodeWithTag("main-menu-root-container")
            .assertIsDisplayed()
    }

    fun assertAddButtonIsDisplayed() = with(composeUiTest) {
        onNodeWithTag("main-menu-add-button")
            .assertIsDisplayed()
    }
}
