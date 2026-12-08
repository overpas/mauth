package by.overpas.mauth.feature.export.ui

import androidx.compose.ui.test.hasTestTag
import com.atiurin.ultron.extensions.assertContentDescriptionEquals
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertExists
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertIsEnabled
import com.atiurin.ultron.extensions.assertIsNotEnabled
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.click

object ExportCodesPage {

    private val rootContainer = hasTestTag(ExportTags.CODES_ROOT_CONTAINER)
    private val closeButton = hasTestTag(ExportTags.CODES_CLOSE_BUTTON)
    private val title = hasTestTag(ExportTags.CODES_TITLE)
    private val position = hasTestTag(ExportTags.CODES_POSITION)
    private val qr = hasTestTag(ExportTags.CODES_QR)
    private val accounts = hasTestTag(ExportTags.CODES_ACCOUNTS)
    private val progressLine = hasTestTag(ExportTags.CODES_PROGRESS_LINE)
    private val accountTitle = hasTestTag(ExportTags.CODES_ACCOUNT_TITLE)
    private val accountSubtitle = hasTestTag(ExportTags.CODES_ACCOUNT_SUBTITLE)
    private val help = hasTestTag(ExportTags.CODES_HELP)
    private val previousButton = hasTestTag(ExportTags.CODES_PREVIOUS_BUTTON)
    private val nextButton = hasTestTag(ExportTags.CODES_NEXT_BUTTON)
    private val doneButton = hasTestTag(ExportTags.CODES_DONE_BUTTON)

    fun assertIsDisplayed() {
        rootContainer.assertIsDisplayed()
    }

    fun assertTitleEquals(text: String) {
        title.assertTextEquals(text)
    }

    fun assertCloseDescriptionEquals(text: String) {
        closeButton.assertContentDescriptionEquals(text)
    }

    fun clickCloseButton() {
        closeButton.click()
    }

    fun assertPositionEquals(text: String) {
        position.assertTextEquals(text)
    }

    fun assertQrIsDisplayed() {
        qr.assertIsDisplayed()
    }

    fun assertQrExists() {
        qr.assertExists()
    }

    fun assertAccountsEquals(text: String) {
        accounts.assertTextEquals(text)
    }

    fun assertProgressLineDescriptionEquals(text: String) {
        progressLine.assertContentDescriptionEquals(text)
    }

    fun assertAccountTitleEquals(text: String) {
        accountTitle.assertTextEquals(text)
    }

    fun assertAccountSubtitleEquals(text: String) {
        accountSubtitle.assertTextEquals(text)
    }

    fun assertAccountSubtitleDoesNotExist() {
        accountSubtitle.assertDoesNotExist()
    }

    fun assertHelpEquals(text: String) {
        help.assertTextEquals(text)
    }

    fun assertPreviousButtonIsEnabled() {
        previousButton.assertIsEnabled()
    }

    fun assertPreviousButtonIsNotEnabled() {
        previousButton.assertIsNotEnabled()
    }

    fun assertPreviousButtonDoesNotExist() {
        previousButton.assertDoesNotExist()
    }

    fun clickPreviousButton() {
        previousButton.click()
    }

    fun assertNextButtonTextEquals(text: String) {
        nextButton.assertTextEquals(text)
    }

    fun assertNextButtonDoesNotExist() {
        nextButton.assertDoesNotExist()
    }

    fun clickNextButton() {
        nextButton.click()
    }

    fun assertDoneButtonTextEquals(text: String) {
        doneButton.assertTextEquals(text)
    }

    fun assertDoneButtonDoesNotExist() {
        doneButton.assertDoesNotExist()
    }

    fun clickDoneButton() {
        doneButton.click()
    }
}
