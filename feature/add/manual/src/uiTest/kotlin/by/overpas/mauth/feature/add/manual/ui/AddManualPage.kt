package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.ui.test.node
import by.overpas.mauth.feature.add.manual.AddManualComponent

@OptIn(ExperimentalTestApi::class)
class AddManualPage(
    private val component: AddManualComponent,
    private val composeUiTest: ComposeUiTest,
) {

    private val rootContainer = node(Tags.ROOT_CONTAINER)
    private val nameField = node(Tags.NAME_FIELD)
    private val issuerField = node(Tags.ISSUER_FIELD)
    private val secretField = node(Tags.SECRET_FIELD)
    private val additionalPropertiesLabel = node(Tags.ADDITIONAL_PROPERTIES_LABEL)
    private val counterField = node(Tags.COUNTER_FIELD)
    private val periodField = node(Tags.PERIOD_FIELD)
    private val typeField = node(Tags.TYPE_FIELD)
    private val typeMenu = node(Tags.TYPE_MENU)
    private val hotpTypeMenuItem = node(Tags.typeMenuItem(OtpType.HOTP))
    private val hashingAlgorithmField = node(Tags.HASHING_ALGORITHM_FIELD)
    private val digitsField = node(Tags.DIGITS_FIELD)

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

    fun clickAdditionalProperties() = with(composeUiTest) {
        additionalPropertiesLabel()
            .performClick()
    }

    fun clickType() = with(composeUiTest) {
        typeField()
            .performClick()
    }

    fun clickHotpType() = with(composeUiTest) {
        hotpTypeMenuItem()
            .performClick()
    }

    fun assertAddManualRootContainerIsDisplayed() = with(composeUiTest) {
        rootContainer()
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
        typeField()
            .assertIsDisplayed()
    }

    fun assertHashingAlgorithmFieldDisplayed() = with(composeUiTest) {
        hashingAlgorithmField()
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
        digitsField()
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

    fun assertTypeMenuExpanded() = with(composeUiTest) {
        typeMenu()
            .assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
    }

    fun assertTypeMenuCollapsed() = with(composeUiTest) {
        typeMenu()
            .assertDoesNotExist()
    }
}
