package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasTextExactly
import androidx.compose.ui.test.isEnabled
import androidx.compose.ui.test.isNotEnabled
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.test.waitUntilDoesNotExist
import androidx.compose.ui.test.waitUntilExactlyOneExists
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.ui.test.UI_TEST_TIMEOUT_MILLIS
import by.overpas.mauth.core.ui.test.node
import by.overpas.mauth.feature.add.manual.AddManualComponent
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalTestApi::class)
class AddManualPage(
    private val composeUiTest: ComposeUiTest,
) {

    private val rootContainer = node(AddManualTags.ROOT_CONTAINER)
    private val nameField = node(AddManualTags.NAME_FIELD)
    private val nameFieldError = node(AddManualTags.NAME_FIELD_ERROR)
    private val issuerField = node(AddManualTags.ISSUER_FIELD)
    private val secretField = node(AddManualTags.SECRET_FIELD)
    private val secretFieldError = node(AddManualTags.SECRET_FIELD_ERROR)
    private val noteField = node(AddManualTags.NOTE_FIELD)
    private val additionalPropertiesLabel = node(AddManualTags.ADDITIONAL_PROPERTIES_LABEL)
    private val counterField = node(AddManualTags.COUNTER_FIELD)
    private val counterFieldError = node(AddManualTags.COUNTER_FIELD_ERROR)
    private val periodField = node(AddManualTags.PERIOD_FIELD)
    private val periodMenu = node(AddManualTags.PERIOD_MENU)
    private val sixtySecondsPeriodMenuItem = node(AddManualTags.periodMenuItem(60.seconds))
    private val typeField = node(AddManualTags.TYPE_FIELD)
    private val typeMenu = node(AddManualTags.TYPE_MENU)
    private val hotpTypeMenuItem = node(AddManualTags.typeMenuItem(OtpType.HOTP))
    private val hashingAlgorithmField = node(AddManualTags.HASHING_ALGORITHM_FIELD)
    private val hashingAlgorithmMenu = node(AddManualTags.HASHING_ALGORITHM_MENU)
    private val sha256HashingAlgorithmMenuItem = node(AddManualTags.hashingAlgorithmMenuItem(HashingAlgorithm.SHA256))
    private val digitsField = node(AddManualTags.DIGITS_FIELD)
    private val digitsMenu = node(AddManualTags.DIGITS_MENU)
    private val eightDigitsMenuItem = node(AddManualTags.digitsMenuItem(8))
    private val saveButton = node(AddManualTags.SAVE_BUTTON)

    fun setContent(component: AddManualComponent) = with(composeUiTest) {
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

    fun typeEmptyName() = with(composeUiTest) {
        nameField()
            .performTextInput("?")
        nameField()
            .performTextClearance()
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
        secretField()
            .performTextInput("?")
        secretField()
            .performTextClearance()
    }

    fun typeNote(note: String) = with(composeUiTest) {
        noteField()
            .performTextInput(note)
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

    fun clickDigits() = with(composeUiTest) {
        digitsField()
            .performClick()
    }

    fun clickEightDigits() = with(composeUiTest) {
        eightDigitsMenuItem()
            .performClick()
    }

    fun clickPeriod() = with(composeUiTest) {
        periodField()
            .performClick()
    }

    fun clickSixtySecondsPeriod() = with(composeUiTest) {
        sixtySecondsPeriodMenuItem()
            .performClick()
    }

    fun typeCounter(counter: String) = with(composeUiTest) {
        counterField()
            .performTextReplacement(counter)
    }

    fun insertIntoCounter(counter: String) = with(composeUiTest) {
        counterField()
            .performTextInput(counter)
    }

    fun insertAtEndOfCounter(counter: String) = with(composeUiTest) {
        val currentLength = counterField()
            .fetchSemanticsNode()
            .config[SemanticsProperties.EditableText]
            .text
            .length
        counterField()
            .performTextInputSelection(TextRange(currentLength))
        counterField()
            .performTextInput(counter)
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

    fun clickSave() = with(composeUiTest) {
        saveButton()
            .performClick()
    }

    fun assertSaveButtonIsDisplayed() = with(composeUiTest) {
        saveButton()
            .performScrollTo()
            .assertIsDisplayed()
    }

    fun assertSaveButtonIsEnabled() = with(composeUiTest) {
        waitUntilExactlyOneExists(
            matcher = hasTestTag(AddManualTags.SAVE_BUTTON) and isEnabled(),
        )
    }

    fun assertSaveButtonIsDisabled() = with(composeUiTest) {
        waitUntilExactlyOneExists(
            matcher = hasTestTag(AddManualTags.SAVE_BUTTON) and isNotEnabled(),
        )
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
        waitUntilExactlyOneExists(
            matcher = hasTestTag(AddManualTags.NAME_FIELD) and hasTextExactly(name),
        )
    }

    fun assertNameErrorIsDisplayed() = with(composeUiTest) {
        nameFieldError()
            .assertIsDisplayed()
    }

    fun assertNameErrorIsNotDisplayed() = with(composeUiTest) {
        waitUntilDoesNotExist(
            matcher = hasTestTag(AddManualTags.NAME_FIELD_ERROR),
        )
    }

    fun assertIssuerEquals(issuer: String) = with(composeUiTest) {
        waitUntilExactlyOneExists(
            matcher = hasTestTag(AddManualTags.ISSUER_FIELD) and hasTextExactly(issuer),
        )
    }

    fun assertSecretEquals(secret: String) = with(composeUiTest) {
        waitUntilExactlyOneExists(
            matcher = hasTestTag(AddManualTags.SECRET_FIELD) and hasTextExactly(secret),
        )
    }

    fun assertNoteEquals(note: String) = with(composeUiTest) {
        waitUntilExactlyOneExists(
            matcher = hasTestTag(AddManualTags.NOTE_FIELD) and hasTextExactly(note),
        )
    }

    fun assertSecretErrorIsDisplayed() = with(composeUiTest) {
        secretFieldError()
            .assertIsDisplayed()
    }

    fun assertDigitsEquals(digits: String) = with(composeUiTest) {
        waitUntilExactlyOneExists(
            matcher = hasTestTag(AddManualTags.DIGITS_FIELD) and hasText(digits),
        )
    }

    fun assertPeriodEquals(period: String) = with(composeUiTest) {
        waitUntilExactlyOneExists(
            matcher = hasTestTag(AddManualTags.PERIOD_FIELD) and hasText(period),
        )
    }

    fun assertCounterEquals(counter: String) = with(composeUiTest) {
        waitUntilExactlyOneExists(
            matcher = hasTestTag(AddManualTags.COUNTER_FIELD) and hasTextExactly(counter),
        )
    }

    fun assertCounterIsEmpty() = with(composeUiTest) {
        waitUntilExactlyOneExists(
            matcher = hasTestTag(AddManualTags.COUNTER_FIELD) and hasTextExactly(""),
        )
    }

    fun assertCounterErrorIsDisplayed() = with(composeUiTest) {
        counterFieldError()
            .performScrollTo()
            .assertIsDisplayed()
    }

    fun assertCounterErrorIsNotDisplayed() = with(composeUiTest) {
        waitUntilDoesNotExist(
            matcher = hasTestTag(AddManualTags.COUNTER_FIELD_ERROR),
        )
    }

    fun assertCounterErrorMentions(bound: String) = with(composeUiTest) {
        waitUntilExactlyOneExists(
            matcher = hasTestTag(AddManualTags.COUNTER_FIELD_ERROR) and hasText(bound, substring = true),
        )
    }

    fun assertIssuerFieldIsDisplayed() = with(composeUiTest) {
        issuerField()
            .assertIsDisplayed()
    }

    fun assertSecretFieldIsDisplayed() = with(composeUiTest) {
        secretField()
            .assertIsDisplayed()
    }

    fun assertNoteFieldIsDisplayed() = with(composeUiTest) {
        noteField()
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
        waitUntilDoesNotExist(
            matcher = hasTestTag(AddManualTags.PERIOD_FIELD),
        )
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
        waitUntilDoesNotExist(
            matcher = hasTestTag(AddManualTags.COUNTER_FIELD),
        )
    }

    fun assertTypeMenuExpanded() = with(composeUiTest) {
        typeMenu()
            .assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
    }

    fun assertTypeMenuCollapsed() = with(composeUiTest) {
        waitUntilDoesNotExist(
            matcher = hasTestTag(AddManualTags.TYPE_MENU),
        )
    }

    fun assertPeriodMenuExpanded() = with(composeUiTest) {
        periodMenu()
            .assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
    }

    fun assertPeriodMenuCollapsed() = with(composeUiTest) {
        waitUntilDoesNotExist(
            matcher = hasTestTag(AddManualTags.PERIOD_MENU),
        )
    }

    fun assertDigitsMenuExpanded() = with(composeUiTest) {
        digitsMenu()
            .assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
    }

    fun assertDigitsMenuCollapsed() = with(composeUiTest) {
        waitUntilDoesNotExist(
            matcher = hasTestTag(AddManualTags.DIGITS_MENU),
        )
    }

    fun assertHashingAlgorithmMenuExpanded() = with(composeUiTest) {
        hashingAlgorithmMenu()
            .assert(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
    }

    fun assertHashingAlgorithmMenuCollapsed() = with(composeUiTest) {
        waitUntilDoesNotExist(
            matcher = hasTestTag(AddManualTags.HASHING_ALGORITHM_MENU),
        )
    }
}
