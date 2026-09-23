package by.overpas.mauth.feature.main.menu.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.feature.main.menu.MainMenuComponent
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.click

object MainMenuPage {

    private val rootContainer = hasTestTag(MainMenuTags.ROOT_CONTAINER)
    private val addButton = hasTestTag(MainMenuTags.ADD_BUTTON)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(component: MainMenuComponent) {
        setContent {
            MainMenuUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun clickAddButton() {
        addButton.click()
    }

    fun assertMainMenuRootContainerIsDisplayed() {
        rootContainer.assertIsDisplayed()
    }

    fun assertAddButtonIsDisplayed() {
        addButton.assertIsDisplayed()
    }
}
