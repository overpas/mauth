package by.overpas.mauth.feature.edit.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.feature.edit.EditAccountComponent
import com.atiurin.ultron.core.common.options.TextContainsOption
import com.atiurin.ultron.core.compose.nodeinteraction.click
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertIsEnabled
import com.atiurin.ultron.extensions.assertIsNotEnabled
import com.atiurin.ultron.extensions.assertTextContains
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.clearText
import com.atiurin.ultron.extensions.click
import com.atiurin.ultron.extensions.replaceText
import com.atiurin.ultron.extensions.scrollTo
import com.atiurin.ultron.extensions.typeText
import com.atiurin.ultron.extensions.withAssertion

object EditAccountPage {

    private val rootContainer = hasTestTag(EditAccountTags.ROOT_CONTAINER)
    private val backButton = hasTestTag(EditAccountTags.BACK_BUTTON)
    private val banner = hasTestTag(EditAccountTags.BANNER)
    private val bannerTitle = hasTestTag(EditAccountTags.BANNER_TITLE)
    private val bannerBody = hasTestTag(EditAccountTags.BANNER_BODY)
    private val nameField = hasTestTag(EditAccountTags.NAME_FIELD)
    private val nameFieldError = hasTestTag(EditAccountTags.NAME_FIELD_ERROR)
    private val issuerField = hasTestTag(EditAccountTags.ISSUER_FIELD)
    private val noteField = hasTestTag(EditAccountTags.NOTE_FIELD)
    private val saveButton = hasTestTag(EditAccountTags.SAVE_BUTTON)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(component: EditAccountComponent) {
        setContent {
            EditAccountUi(
                component = component,
                modifier = Modifier.fillMaxSize(),
            )
        }
    }

    fun typeName(name: String) {
        nameField.typeText(name)
    }

    fun replaceName(name: String) {
        nameField.replaceText(name)
    }

    fun clearName() {
        nameField.clearText()
    }

    fun clickSave(assertion: () -> Unit = {}) {
        saveButton.withAssertion(block = assertion).click()
    }

    fun clickBack(assertion: () -> Unit = {}) {
        backButton.withAssertion(block = assertion).click()
    }

    fun assertEditAccountRootContainerIsDisplayed() {
        rootContainer.assertIsDisplayed()
    }

    fun assertNameEquals(name: String) {
        nameField.assertTextEquals(name)
    }

    fun assertIssuerEquals(issuer: String) {
        issuerField.scrollTo().assertTextEquals(issuer)
    }

    fun assertNoteEquals(note: String) {
        noteField.scrollTo().assertTextEquals(note)
    }

    fun assertNameErrorIsDisplayed() {
        nameFieldError.scrollTo().assertIsDisplayed()
    }

    fun assertNameErrorIsNotDisplayed() {
        nameFieldError.assertDoesNotExist()
    }

    fun assertSaveButtonIsEnabled() {
        saveButton.assertIsEnabled()
    }

    fun assertSaveButtonIsNotEnabled() {
        saveButton.assertIsNotEnabled()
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
}
