package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasTextExactly
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.waitUntilDoesNotExist
import androidx.compose.ui.test.waitUntilExactlyOneExists
import by.overpas.mauth.core.otp.HashingAlgorithm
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
    private val secretFieldError = node(Tags.SECRET_FIELD_ERROR)
    private val additionalPropertiesLabel = node(Tags.ADDITIONAL_PROPERTIES_LABEL)
    private val counterField = node(Tags.COUNTER_FIELD)
    private val periodField = node(Tags.PERIOD_FIELD)
    private val typeField = node(Tags.TYPE_FIELD)
    private val typeMenu = node(Tags.TYPE_MENU)
    private val hotpTypeMenuItem = node(Tags.typeMenuItem(OtpType.HOTP))
    private val hashingAlgorithmField = node(Tags.HASHING_ALGORITHM_FIELD)
    private val hashingAlgorithmMenu = node(Tags.HASHING_ALGORITHM_MENU)
    private val sha256HashingAlgorithmMenuItem = node(Tags.hashingAlgorithmMenuItem(HashingAlgorithm.SHA256))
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

    fun typeEmptySecret() = with(composeUiTest) {
        // A String-based TextField reports an edit only when the text actually changes, so an
        // empty secret has to arrive as the clearing of a non-empty one to reach the store.
        secretField()
            .performTextInput("?")
        secretField()
            .performTextClearance()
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

    fun typeDigits(digits: String) = with(composeUiTest) {
        digitsField()
            .performTextReplacement(digits)
    }

    fun typePeriod(period: String) = with(composeUiTest) {
        periodField()
            .performTextReplacement(period)
    }

    fun typeCounter(counter: String) = with(composeUiTest) {
        counterField()
            .performTextReplacement(counter)
    }

    fun insertIntoDigits(digits: String) = with(composeUiTest) {
        digitsField()
            .performTextInput(digits)
    }

    fun clearDigits() = with(composeUiTest) {
        digitsField()
            .performTextClearance()
    }

    fun clearPeriod() = with(composeUiTest) {
        periodField()
            .performTextClearance()
    }

    fun clearCounter() = with(composeUiTest) {
        counterField()
            .performTextClearance()
    }

    fun clickHashingAlgorithm() = with(composeUiTest) {
        hashingAlgorithmField()
            .performClick()
    }

    fun clickSha256HashingAlgorithm() = with(composeUiTest) {
        sha256HashingAlgorithmMenuItem()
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
        waitUntilExactlyOneExists(hasTestTag(Tags.NAME_FIELD) and hasTextExactly(name))
    }

    fun assertIssuerEquals(issuer: String) = with(composeUiTest) {
        waitUntilExactlyOneExists(hasTestTag(Tags.ISSUER_FIELD) and hasTextExactly(issuer))
    }

    fun assertSecretEquals(secret: String) = with(composeUiTest) {
        waitUntilExactlyOneExists(hasTestTag(Tags.SECRET_FIELD) and hasTextExactly(secret))
    }

    fun assertSecretErrorIsDisplayed() = with(composeUiTest) {
        secretFieldError()
            .assertIsDisplayed()
    }

    fun assertDigitsEquals(digits: String) = with(composeUiTest) {
        waitUntilExactlyOneExists(hasTestTag(Tags.DIGITS_FIELD) and hasTextExactly(digits))
    }

    fun assertPeriodEquals(period: String) = with(composeUiTest) {
        waitUntilExactlyOneExists(hasTestTag(Tags.PERIOD_FIELD) and hasTextExactly(period))
    }

    fun assertCounterEquals(counter: String) = with(composeUiTest) {
        waitUntilExactlyOneExists(hasTestTag(Tags.COUNTER_FIELD) and hasTextExactly(counter))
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
        waitUntilDoesNotExist(hasTestTag(Tags.PERIOD_FIELD))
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
        waitUntilDoesNotExist(hasTestTag(Tags.COUNTER_FIELD))
    }

    fun assertTypeMenuExpanded() = with(composeUiTest) {
        typeMenu()
            .assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
    }

    fun assertTypeMenuCollapsed() = with(composeUiTest) {
        waitUntilDoesNotExist(hasTestTag(Tags.TYPE_MENU))
    }

    fun assertHashingAlgorithmMenuExpanded() = with(composeUiTest) {
        hashingAlgorithmMenu()
            .assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
    }

    fun assertHashingAlgorithmMenuCollapsed() = with(composeUiTest) {
        waitUntilDoesNotExist(hasTestTag(Tags.HASHING_ALGORITHM_MENU))
    }
}
