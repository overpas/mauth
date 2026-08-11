package by.overpas.mauth.feature.add.manual

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTextInput

@OptIn(ExperimentalTestApi::class)
class AddManualPage(
    private val component: AddManualComponent,
    private val composeUiTest: ComposeUiTest,
) {

    fun setContent() = with(composeUiTest) {
        setContent {
            AddManualUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun typeName(name: String) = with(composeUiTest) {
        onNodeWithTag("add-manual-name-field")
            .performTextInput(name)
    }

    fun typeIssuer(issuer: String) = with(composeUiTest) {
        onNodeWithTag("add-manual-issuer-field")
            .performTextInput(issuer)
    }

    fun typeSecret(secret: String) = with(composeUiTest) {
        onNodeWithTag("add-manual-secret-field")
            .performTextInput(secret)
    }

    fun assertAddManualRootContainerIsDisplayed() = with(composeUiTest) {
        onNodeWithTag("add-manual-root-container")
            .assertIsDisplayed()
    }

    fun assertNameFieldIsDisplayed() = with(composeUiTest) {
        onNodeWithTag("add-manual-name-field")
            .assertIsDisplayed()
    }

    fun assertNameEquals(name: String) = with(composeUiTest) {
        onNodeWithTag("add-manual-name-field")
            .assertTextEquals(name)
    }

    fun assertIssuerEquals(issuer: String) = with(composeUiTest) {
        onNodeWithTag("add-manual-issuer-field")
            .assertTextEquals(issuer)
    }

    fun assertSecretEquals(secret: String) = with(composeUiTest) {
        onNodeWithTag("add-manual-secret-field")
            .assertTextEquals(secret)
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
