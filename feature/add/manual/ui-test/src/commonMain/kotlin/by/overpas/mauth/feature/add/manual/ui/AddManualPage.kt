package by.overpas.mauth.feature.add.manual.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.pressKey
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.feature.add.manual.AddManualComponent
import com.atiurin.ultron.core.common.options.TextContainsOption
import com.atiurin.ultron.core.compose.nodeinteraction.click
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
import com.atiurin.ultron.extensions.perform
import com.atiurin.ultron.extensions.replaceText
import com.atiurin.ultron.extensions.scrollTo
import com.atiurin.ultron.extensions.setSelection
import com.atiurin.ultron.extensions.typeText
import com.atiurin.ultron.extensions.withAssertion
import kotlin.time.Duration.Companion.seconds

object AddManualPage {

    private val rootContainer = hasTestTag(AddManualTags.ROOT_CONTAINER)
    private val backButton = hasTestTag(AddManualTags.BACK_BUTTON)
    private val banner = hasTestTag(AddManualTags.BANNER)
    private val bannerTitle = hasTestTag(AddManualTags.BANNER_TITLE)
    private val bannerBody = hasTestTag(AddManualTags.BANNER_BODY)
    private val nameField = hasTestTag(AddManualTags.NAME_FIELD)
    private val nameFieldError = hasTestTag(AddManualTags.NAME_FIELD_ERROR)
    private val issuerField = hasTestTag(AddManualTags.ISSUER_FIELD)
    private val secretField = hasTestTag(AddManualTags.SECRET_FIELD)
    private val secretFieldError = hasTestTag(AddManualTags.SECRET_FIELD_ERROR)
    private val secretRevealButton = hasTestTag(AddManualTags.SECRET_REVEAL_BUTTON)
    private val noteField = hasTestTag(AddManualTags.NOTE_FIELD)
    private val additionalPropertiesLabel = hasTestTag(AddManualTags.ADDITIONAL_PROPERTIES_LABEL)
    private val counterField = hasTestTag(AddManualTags.COUNTER_FIELD)
    private val periodField = hasTestTag(AddManualTags.PERIOD_FIELD)
    private val sixtySecondsPeriodMenuItem = hasTestTag(AddManualTags.periodMenuItem(60.seconds))
    private val totpTypeOption = hasTestTag(AddManualTags.typeOption(OtpType.TOTP))
    private val hotpTypeOption = hasTestTag(AddManualTags.typeOption(OtpType.HOTP))
    private val sha1HashingAlgorithmOption =
        hasTestTag(AddManualTags.hashingAlgorithmOption(HashingAlgorithm.SHA1))
    private val sha256HashingAlgorithmOption =
        hasTestTag(AddManualTags.hashingAlgorithmOption(HashingAlgorithm.SHA256))
    private val digitsField = hasTestTag(AddManualTags.DIGITS_FIELD)
    private val eightDigitsMenuItem = hasTestTag(AddManualTags.digitsMenuItem(8))
    private val saveButton = hasTestTag(AddManualTags.SAVE_BUTTON)
    private val saveHint = hasTestTag(AddManualTags.SAVE_HINT)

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
        issuerField.scrollTo()
        issuerField.typeText(issuer)
    }

    fun typeSecret(secret: String) {
        secretField.scrollTo()
        secretField.typeText(secret)
    }

    fun typeEmptySecret() {
        secretField.scrollTo()
        secretField.typeText("?")
        secretField.clearText()
    }

    fun typeNote(note: String) {
        noteField.scrollTo()
        noteField.typeText(note)
    }

    fun clickAdditionalProperties() {
        additionalPropertiesLabel.scrollTo()
        additionalPropertiesLabel.click()
    }

    fun clickDigits() {
        digitsField.scrollTo()
        digitsField.click()
    }

    fun clickEightDigits() {
        eightDigitsMenuItem.click()
    }

    fun clickPeriod() {
        periodField.scrollTo()
        periodField.click()
    }

    fun clickSixtySecondsPeriod() {
        sixtySecondsPeriodMenuItem.click()
    }

    fun typeCounter(counter: String) {
        counterField.scrollTo().replaceText(counter)
    }

    fun insertIntoCounter(counter: String) {
        counterField.scrollTo().typeText(counter)
    }

    fun insertAtEndOfCounter(counter: String) {
        val currentLength = counterField
            .getNodeConfigProperty(SemanticsProperties.EditableText)
            .text
            .length
        counterField.setSelection(
            startIndex = currentLength,
            endIndex = currentLength,
            traversalMode = false,
        )
        counterField.scrollTo().typeText(counter)
    }

    fun clearCounter() {
        counterField.scrollTo().clearText()
    }

    fun removeLastCharacterOfSecret() {
        val length = secretField
            .scrollTo()
            .getNodeConfigProperty(SemanticsProperties.EditableText)
            .length
        secretField.setSelection(startIndex = length, endIndex = length, traversalMode = false)
        secretField.perform { node -> node.performKeyInput { pressKey(Key.Backspace) } }
    }

    fun clickSave(assertion: () -> Unit = {}) {
        saveButton.withAssertion(block = assertion).click()
    }

    fun assertSaveButtonIsDisplayed() {
        saveButton.assertIsDisplayed()
    }

    fun assertSaveButtonIsEnabled() {
        saveButton.assertIsEnabled()
    }

    fun assertSaveButtonIsNotEnabled() {
        saveButton.assertIsNotEnabled()
    }

    fun assertSaveHintIsDisplayed() {
        saveHint.assertIsDisplayed()
    }

    fun assertSaveHintIsNotDisplayed() {
        saveHint.assertDoesNotExist()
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
        nameFieldError.scrollTo()
        nameFieldError.assertIsDisplayed()
    }

    fun assertNameErrorIsNotDisplayed() {
        nameFieldError.assertDoesNotExist()
    }

    fun assertIssuerEquals(issuer: String) {
        issuerField.assertTextEquals(issuer)
    }

    fun assertNoteEquals(note: String) {
        noteField.assertTextEquals(note)
    }

    fun assertSecretErrorIsDisplayed() {
        secretFieldError.scrollTo()
        secretFieldError.assertIsDisplayed()
    }

    fun assertSecretErrorEquals(error: String) {
        secretFieldError.scrollTo()
        secretFieldError.assertTextEquals(error)
    }

    fun assertSecretErrorIsNotDisplayed() {
        secretFieldError.assertDoesNotExist()
    }

    fun assertDigitsEquals(digits: String) {
        digitsField.scrollTo().assertTextContains(digits)
    }

    fun assertPeriodEquals(period: String) {
        periodField.scrollTo().assertTextContains(period, TextContainsOption(substring = true))
    }

    fun assertCounterEquals(counter: String) {
        counterField.scrollTo().assertTextEquals(counter)
    }

    fun assertIssuerFieldIsDisplayed() {
        issuerField.scrollTo()
        issuerField.assertIsDisplayed()
    }

    fun assertSecretFieldIsDisplayed() {
        secretField.scrollTo()
        secretField.assertIsDisplayed()
    }

    fun assertNoteFieldIsDisplayed() {
        noteField.scrollTo()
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

    fun assertPeriodFieldDisplayed() {
        periodField.scrollTo().assertIsDisplayed()
    }

    fun assertPeriodFieldNotDisplayed() {
        periodField.assertDoesNotExist()
    }

    fun assertDigitsFieldDisplayed() {
        digitsField.scrollTo().assertIsDisplayed()
    }

    fun assertCounterFieldDisplayed() {
        counterField.scrollTo().assertIsDisplayed()
    }

    fun assertCounterFieldNotDisplayed() {
        counterField.assertDoesNotExist()
    }

    fun clickHotpType() {
        hotpTypeOption.scrollTo()
        hotpTypeOption.click()
    }

    fun clickSha256HashingAlgorithm() {
        sha256HashingAlgorithmOption.scrollTo()
        sha256HashingAlgorithmOption.click()
    }

    fun clickBack(assertion: () -> Unit = {}) {
        backButton.withAssertion(block = assertion).click()
    }

    fun pressEscape() {
        rootContainer.perform { interaction ->
            interaction.performKeyInput {
                keyDown(Key.Escape)
                keyUp(Key.Escape)
            }
        }
    }

    fun clickRevealSecret() {
        secretRevealButton.click()
    }

    fun assertSecretEquals(secret: String) {
        secretField.assertTextEquals(secret)
    }

    fun assertSecretIsHidden() {
        (secretRevealButton and hasContentDescription("Show secret key")).assertIsDisplayed()
    }

    fun assertSecretIsRevealed() {
        (secretRevealButton and hasContentDescription("Hide secret key")).assertIsDisplayed()
    }

    fun assertBannerIsDisplayed() {
        banner.assertIsDisplayed()
    }

    fun assertBannerIsNotDisplayed() {
        banner.assertDoesNotExist()
    }

    fun assertBannerTitleEquals(title: String) {
        bannerTitle.assertTextEquals(title)
    }

    fun assertBannerBodyContains(text: String) {
        bannerBody.assertTextContains(text, TextContainsOption(substring = true))
    }

    fun assertSummaryContains(summary: String) {
        additionalPropertiesLabel.assertTextContains(summary, TextContainsOption(substring = true))
    }

    fun assertTextIsDisplayed(text: String) {
        hasText(text).assertIsDisplayed()
    }

    fun assertTotpTypeIsSelected() {
        totpTypeOption.scrollTo().assertMatches(isSelected())
    }

    fun assertHotpTypeIsSelected() {
        hotpTypeOption.scrollTo().assertMatches(isSelected())
    }

    fun assertSha1HashingAlgorithmIsSelected() {
        sha1HashingAlgorithmOption.scrollTo().assertMatches(isSelected())
    }

    fun assertSha256HashingAlgorithmIsSelected() {
        sha256HashingAlgorithmOption.scrollTo().assertMatches(isSelected())
    }

    fun assertTypeFieldDisplayed() {
        totpTypeOption.scrollTo().assertIsDisplayed()
    }

    fun assertHashingAlgorithmFieldDisplayed() {
        sha1HashingAlgorithmOption.scrollTo().assertIsDisplayed()
    }

    fun assertPeriodMenuExpanded() {
        sixtySecondsPeriodMenuItem.assertIsDisplayed()
    }

    fun assertPeriodMenuCollapsed() {
        sixtySecondsPeriodMenuItem.assertDoesNotExist()
    }

    fun assertDigitsMenuExpanded() {
        eightDigitsMenuItem.assertIsDisplayed()
    }

    fun assertDigitsMenuCollapsed() {
        eightDigitsMenuItem.assertDoesNotExist()
    }
}
