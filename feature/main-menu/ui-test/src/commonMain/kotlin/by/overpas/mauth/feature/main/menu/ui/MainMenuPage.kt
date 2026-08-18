package by.overpas.mauth.feature.main.menu.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.performClick
import by.overpas.mauth.core.ui.test.node
import by.overpas.mauth.feature.main.menu.MainMenuComponent

@OptIn(ExperimentalTestApi::class)
class MainMenuPage(
    private val composeUiTest: ComposeUiTest,
) {

    private val rootContainer = node(MainMenuTags.ROOT_CONTAINER)
    private val addButton = node(MainMenuTags.ADD_BUTTON)

    fun setContent(component: MainMenuComponent) = with(composeUiTest) {
        setContent {
            MainMenuUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun clickAddButton() = with(composeUiTest) {
        addButton()
            .performClick()
    }

    fun assertMainMenuRootContainerIsDisplayed() = with(composeUiTest) {
        rootContainer()
            .assertIsDisplayed()
    }

    fun assertAddButtonIsDisplayed() = with(composeUiTest) {
        addButton()
            .assertIsDisplayed()
    }
}
