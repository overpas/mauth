package by.overpas.mauth.feature.add.manual

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithTag

@OptIn(ExperimentalTestApi::class)
class AddManualPage(
    private val composeUiTest: ComposeUiTest,
) {

    fun setContent() = with(composeUiTest) {
        setContent {
            AddManualUi(
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun assertAddManualRootContainerIsDisplayed() = with(composeUiTest) {
        onNodeWithTag("add-manual-root-container")
            .assertIsDisplayed()
    }

    fun assertNameFieldIsDisplayed() = with(composeUiTest) {
        onNodeWithTag("add-manual-name-field")
            .assertIsDisplayed()
    }

    fun assertIssuerFieldIsDisplayed() = with(composeUiTest) {
        onNodeWithTag("add-manual-name-field")
            .assertIsDisplayed()
    }

    fun assertSecretFieldIsDisplayed() = with(composeUiTest) {
        onNodeWithTag("add-manual-secret-field")
            .assertIsDisplayed()
    }
}
