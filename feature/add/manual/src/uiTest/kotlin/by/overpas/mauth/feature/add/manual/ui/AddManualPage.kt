package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import by.overpas.mauth.feature.add.manual.AddManualComponent

@OptIn(ExperimentalTestApi::class)
class AddManualPage(
    private val component: AddManualComponent,
    private val composeUiTest: ComposeUiTest,
) {

    private val nameField: (ComposeUiTest).() -> SemanticsNodeInteraction = {
        onNodeWithTag(Tags.NAME_FIELD)
    }

    private val issuerField: (ComposeUiTest).() -> SemanticsNodeInteraction = {
        onNodeWithTag(Tags.ISSUER_FIELD)
    }

    private val secretField: (ComposeUiTest).() -> SemanticsNodeInteraction = {
        onNodeWithTag(Tags.SECRET_FIELD)
    }

    private val counterField: (ComposeUiTest).() -> SemanticsNodeInteraction = {
        onNodeWithTag(Tags.COUNTER_FIELD)
    }

    private val periodField: (ComposeUiTest).() -> SemanticsNodeInteraction = {
        onNodeWithTag(Tags.PERIOD_FIELD)
    }

    fun setContent() = with(composeUiTest) {
        setContent {
            AddManualUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun typeName(name: String) = with(composeUiTest) {
        nameField()
            .performTextInput(name)
    }

    fun typeIssuer(issuer: String) = with(composeUiTest) {
        issuerField()
            .performTextInput(issuer)
    }

    fun typeSecret(secret: String) = with(composeUiTest) {
        secretField()
            .performTextInput(secret)
    }

    fun assertAddManualRootContainerIsDisplayed() = with(composeUiTest) {
        onNodeWithTag(Tags.ROOT_CONTAINER)
            .assertIsDisplayed()
    }

    fun assertNameFieldIsDisplayed() = with(composeUiTest) {
        nameField()
            .assertIsDisplayed()
    }

    fun assertNameEquals(name: String) = with(composeUiTest) {
        nameField()
            .assertTextEquals(name)
    }

    fun assertIssuerEquals(issuer: String) = with(composeUiTest) {
        issuerField()
            .assertTextEquals(issuer)
    }

    fun assertSecretEquals(secret: String) = with(composeUiTest) {
        secretField()
            .assertTextEquals(secret)
    }


    fun assertIssuerFieldIsDisplayed() = with(composeUiTest) {
        issuerField()
            .assertIsDisplayed()
    }

    fun assertSecretFieldIsDisplayed() = with(composeUiTest) {
        secretField()
            .assertIsDisplayed()
    }

    fun clickAdditionalProperties() = with(composeUiTest) {
        onNodeWithTag(Tags.ADDITIONAL_PROPERTIES_LABEL)
            .performClick()
    }

    fun assertOnlyTotpAdditionalFieldsAreDisplayed() {
        assertTypeFieldDisplayed()
        assertHashingAlgorithmFieldDisplayed()
        assertPeriodFieldDisplayed()
        assertDigitsFieldDisplayed()
        assertCounterFieldNotDisplayed()
    }

    fun assertOnlyHotpAdditionalFieldsAreDisplayed() {
        assertTypeFieldDisplayed()
        assertHashingAlgorithmFieldDisplayed()
        assertPeriodFieldNotDisplayed()
        assertDigitsFieldDisplayed()
        assertCounterFieldDisplayed()
    }

    fun assertTypeFieldDisplayed() = with(composeUiTest) {
        onNodeWithTag(Tags.TYPE_FIELD)
            .assertIsDisplayed()
    }

    fun assertHashingAlgorithmFieldDisplayed() = with(composeUiTest) {
        onNodeWithTag(Tags.HASHING_ALGORITHM_FIELD)
            .assertIsDisplayed()
    }

    fun assertPeriodFieldDisplayed() = with(composeUiTest) {
        periodField()
            .assertIsDisplayed()
    }

    fun assertPeriodFieldNotDisplayed() = with(composeUiTest) {
        periodField()
            .assertDoesNotExist()
    }

    fun assertDigitsFieldDisplayed() = with(composeUiTest) {
        onNodeWithTag(Tags.DIGITS_FIELD)
            .assertIsDisplayed()
    }

    fun assertCounterFieldDisplayed() = with(composeUiTest) {
        counterField()
            .assertIsDisplayed()
    }

    fun assertCounterFieldNotDisplayed() = with(composeUiTest) {
        counterField()
            .assertDoesNotExist()
    }
}
