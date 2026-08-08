package by.overpas.mauth.feature.main.menu

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag

@OptIn(ExperimentalTestApi::class)
class MainMenuPage(
    private val composeUiTest: ComposeUiTest,
) {

    fun setContent() = with(composeUiTest) {
        setContent {
            MainMenuUi(
                modifier = Modifier.fillMaxSize(),
            )
        }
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
