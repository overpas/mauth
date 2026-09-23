package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.feature.add.manual.AddManualComponent
import com.atiurin.ultron.core.common.options.TextContainsOption
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertIsEnabled
import com.atiurin.ultron.extensions.assertIsNotEnabled
import com.atiurin.ultron.extensions.assertMatches
import com.atiurin.ultron.extensions.assertTextContains
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.clearText
import com.atiurin.ultron.extensions.click
import com.atiurin.ultron.extensions.getNodeConfigProperty
import com.atiurin.ultron.extensions.replaceText
import com.atiurin.ultron.extensions.scrollTo
import com.atiurin.ultron.extensions.setSelection
import com.atiurin.ultron.extensions.typeText
import kotlin.time.Duration.Companion.seconds

object AddManualPage {

    private val rootContainer = hasTestTag(AddManualTags.ROOT_CONTAINER)
    private val nameField = hasTestTag(AddManualTags.NAME_FIELD)
    private val nameFieldError = hasTestTag(AddManualTags.NAME_FIELD_ERROR)
    private val issuerField = hasTestTag(AddManualTags.ISSUER_FIELD)
    private val secretField = hasTestTag(AddManualTags.SECRET_FIELD)
    private val secretFieldError = hasTestTag(AddManualTags.SECRET_FIELD_ERROR)
    private val noteField = hasTestTag(AddManualTags.NOTE_FIELD)
    private val additionalPropertiesLabel = hasTestTag(AddManualTags.ADDITIONAL_PROPERTIES_LABEL)
    private val counterField = hasTestTag(AddManualTags.COUNTER_FIELD)
    private val counterFieldError = hasTestTag(AddManualTags.COUNTER_FIELD_ERROR)
    private val periodField = hasTestTag(AddManualTags.PERIOD_FIELD)
    private val periodMenu = hasTestTag(AddManualTags.PERIOD_MENU)
    private val sixtySecondsPeriodMenuItem = hasTestTag(AddManualTags.periodMenuItem(60.seconds))
    private val typeField = hasTestTag(AddManualTags.TYPE_FIELD)
    private val typeMenu = hasTestTag(AddManualTags.TYPE_MENU)
    private val hotpTypeMenuItem = hasTestTag(AddManualTags.typeMenuItem(OtpType.HOTP))
    private val hashingAlgorithmField = hasTestTag(AddManualTags.HASHING_ALGORITHM_FIELD)
    private val hashingAlgorithmMenu = hasTestTag(AddManualTags.HASHING_ALGORITHM_MENU)
    private val sha256HashingAlgorithmMenuItem =
        hasTestTag(AddManualTags.hashingAlgorithmMenuItem(HashingAlgorithm.SHA256))
    private val digitsField = hasTestTag(AddManualTags.DIGITS_FIELD)
    private val digitsMenu = hasTestTag(AddManualTags.DIGITS_MENU)
    private val eightDigitsMenuItem = hasTestTag(AddManualTags.digitsMenuItem(8))
    private val saveButton = hasTestTag(AddManualTags.SAVE_BUTTON)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(component: AddManualComponent) {
        setContent {
            AddManualUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun typeName(name: String) {
        nameField.typeText(name)
    }

    fun typeEmptyName() {
        nameField.typeText("?")
        nameField.clearText()
    }

    fun typeIssuer(issuer: String) {
        issuerField.typeText(issuer)
    }

    fun typeSecret(secret: String) {
        secretField.typeText(secret)
    }

    fun typeEmptySecret() {
        secretField.typeText("?")
        secretField.clearText()
    }

    fun typeNote(note: String) {
        noteField.typeText(note)
    }

    fun clickAdditionalProperties() {
        additionalPropertiesLabel.click()
    }

    fun clickType() {
        typeField.click()
    }

    fun clickHotpType() {
        hotpTypeMenuItem.click()
    }

    fun clickDigits() {
        digitsField.click()
    }

    fun clickEightDigits() {
        eightDigitsMenuItem.click()
    }

    fun clickPeriod() {
        periodField.click()
    }

    fun clickSixtySecondsPeriod() {
        sixtySecondsPeriodMenuItem.click()
    }

    fun typeCounter(counter: String) {
        counterField.replaceText(counter)
    }

    fun insertIntoCounter(counter: String) {
        counterField.typeText(counter)
    }

    fun insertAtEndOfCounter(counter: String) {
        val currentLength = counterField
            .getNodeConfigProperty(SemanticsProperties.EditableText)
            .text
            .length
        counterField.setSelection(currentLength, currentLength, false)
        counterField.typeText(counter)
    }

    fun clearCounter() {
        counterField.clearText()
    }

    fun clickHashingAlgorithm() {
        hashingAlgorithmField.click()
    }

    fun clickSha256HashingAlgorithm() {
        sha256HashingAlgorithmMenuItem.click()
    }

    fun clickSave() {
        saveButton.click()
    }

    fun assertSaveButtonIsDisplayed() {
        saveButton
            .scrollTo()
            .assertIsDisplayed()
    }

    fun assertSaveButtonIsEnabled() {
        saveButton.assertIsEnabled()
    }

    fun assertSaveButtonIsDisabled() {
        saveButton.assertIsNotEnabled()
    }

    fun assertAddManualRootContainerIsDisplayed() {
        rootContainer.assertIsDisplayed()
    }

    fun assertNameFieldIsDisplayed() {
        nameField.assertIsDisplayed()
    }

    fun assertNameEquals(name: String) {
        nameField.assertTextEquals(name)
    }

    fun assertNameErrorIsDisplayed() {
        nameFieldError.assertIsDisplayed()
    }

    fun assertNameErrorIsNotDisplayed() {
        nameFieldError.assertDoesNotExist()
    }

    fun assertIssuerEquals(issuer: String) {
        issuerField.assertTextEquals(issuer)
    }

    fun assertSecretEquals(secret: String) {
        secretField.assertTextEquals(secret)
    }

    fun assertNoteEquals(note: String) {
        noteField.assertTextEquals(note)
    }

    fun assertSecretErrorIsDisplayed() {
        secretFieldError.assertIsDisplayed()
    }

    fun assertDigitsEquals(digits: String) {
        digitsField.assertTextContains(digits)
    }

    fun assertPeriodEquals(period: String) {
        periodField.assertTextContains(period)
    }

    fun assertCounterEquals(counter: String) {
        counterField.assertTextEquals(counter)
    }

    fun assertCounterIsEmpty() {
        counterField.assertTextEquals("")
    }

    fun assertCounterErrorIsDisplayed() {
        counterFieldError
            .scrollTo()
            .assertIsDisplayed()
    }

    fun assertCounterErrorIsNotDisplayed() {
        counterFieldError.assertDoesNotExist()
    }

    fun assertCounterErrorMentions(bound: String) {
        counterFieldError.assertTextContains(bound, TextContainsOption(substring = true))
    }

    fun assertIssuerFieldIsDisplayed() {
        issuerField.assertIsDisplayed()
    }

    fun assertSecretFieldIsDisplayed() {
        secretField.assertIsDisplayed()
    }

    fun assertNoteFieldIsDisplayed() {
        noteField.assertIsDisplayed()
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

    fun assertTypeFieldDisplayed() {
        typeField.assertIsDisplayed()
    }

    fun assertHashingAlgorithmFieldDisplayed() {
        hashingAlgorithmField.assertIsDisplayed()
    }

    fun assertPeriodFieldDisplayed() {
        periodField.assertIsDisplayed()
    }

    fun assertPeriodFieldNotDisplayed() {
        periodField.assertDoesNotExist()
    }

    fun assertDigitsFieldDisplayed() {
        digitsField.assertIsDisplayed()
    }

    fun assertCounterFieldDisplayed() {
        counterField.assertIsDisplayed()
    }

    fun assertCounterFieldNotDisplayed() {
        counterField.assertDoesNotExist()
    }

    fun assertTypeMenuExpanded() {
        typeMenu.assertMatches(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
    }

    fun assertTypeMenuCollapsed() {
        typeMenu.assertDoesNotExist()
    }

    fun assertPeriodMenuExpanded() {
        periodMenu.assertMatches(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
    }

    fun assertPeriodMenuCollapsed() {
        periodMenu.assertDoesNotExist()
    }

    fun assertDigitsMenuExpanded() {
        digitsMenu.assertMatches(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
    }

    fun assertDigitsMenuCollapsed() {
        digitsMenu.assertDoesNotExist()
    }

    fun assertHashingAlgorithmMenuExpanded() {
        hashingAlgorithmMenu.assertMatches(SemanticsMatcher.keyIsDefined(SemanticsActions.Collapse))
    }

    fun assertHashingAlgorithmMenuCollapsed() {
        hashingAlgorithmMenu.assertDoesNotExist()
    }
}
