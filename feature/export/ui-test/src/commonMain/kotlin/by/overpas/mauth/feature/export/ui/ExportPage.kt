package by.overpas.mauth.feature.export.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import com.atiurin.ultron.extensions.assertContentDescriptionEquals
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertExists
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertIsEnabled
import com.atiurin.ultron.extensions.assertIsNotEnabled
import com.atiurin.ultron.extensions.assertTextContains
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.click
import com.atiurin.ultron.extensions.clickTopCenter

object ExportPage {

    private val pickRootContainer = hasTestTag(ExportTags.PICK_ROOT_CONTAINER)
    private val pickCloseButton = hasTestTag(ExportTags.PICK_CLOSE_BUTTON)
    private val pickTitle = hasTestTag(ExportTags.PICK_TITLE)
    private val pickIntro = hasTestTag(ExportTags.PICK_INTRO)
    private val pickHeading = hasTestTag(ExportTags.PICK_HEADING)
    private val pickCodesItem = hasTestTag(ExportTags.PICK_CODES_ITEM)
    private val pickSingleItem = hasTestTag(ExportTags.PICK_SINGLE_ITEM)
    private val pickFileItem = hasTestTag(ExportTags.PICK_FILE_ITEM)
    private val chooseRootContainer = hasTestTag(ExportTags.CHOOSE_ROOT_CONTAINER)
    private val chooseBackButton = hasTestTag(ExportTags.CHOOSE_BACK_BUTTON)
    private val chooseTitle = hasTestTag(ExportTags.CHOOSE_TITLE)
    private val chooseTickedLine = hasTestTag(ExportTags.CHOOSE_TICKED_LINE)
    private val chooseTickAllButton = hasTestTag(ExportTags.CHOOSE_TICK_ALL_BUTTON)
    private val chooseUnavailableHeading = hasTestTag(ExportTags.CHOOSE_UNAVAILABLE_HEADING)
    private val chooseUnavailableMessage = hasTestTag(ExportTags.CHOOSE_UNAVAILABLE_MESSAGE)
    private val chooseShowButton = hasTestTag(ExportTags.CHOOSE_SHOW_BUTTON)
    private val chooseHint = hasTestTag(ExportTags.CHOOSE_HINT)
    private val warningTitle = hasTestTag(ExportTags.WARNING_TITLE)
    private val warningMessage = hasTestTag(ExportTags.WARNING_MESSAGE)
    private val warningConfirmButton = hasTestTag(ExportTags.WARNING_CONFIRM_BUTTON)
    private val warningCancelButton = hasTestTag(ExportTags.WARNING_CANCEL_BUTTON)
    private val warningScrim = hasContentDescription("Close sheet")
    private val codesRootContainer = hasTestTag(ExportTags.CODES_ROOT_CONTAINER)
    private val codesCloseButton = hasTestTag(ExportTags.CODES_CLOSE_BUTTON)
    private val codesTitle = hasTestTag(ExportTags.CODES_TITLE)
    private val codesPosition = hasTestTag(ExportTags.CODES_POSITION)
    private val codesQr = hasTestTag(ExportTags.CODES_QR)
    private val codesAccounts = hasTestTag(ExportTags.CODES_ACCOUNTS)
    private val codesHelp = hasTestTag(ExportTags.CODES_HELP)
    private val codesPreviousButton = hasTestTag(ExportTags.CODES_PREVIOUS_BUTTON)
    private val codesNextButton = hasTestTag(ExportTags.CODES_NEXT_BUTTON)
    private val codesDoneButton = hasTestTag(ExportTags.CODES_DONE_BUTTON)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(screen: ExportScreen) {
        setContent {
            FlatbirdTheme {
                ExportUi(
                    component = screen.component,
                    modifier = Modifier.fillMaxSize(),
                )
            }
        }
        waitForIdle()
    }

    fun assertPickIsDisplayed() {
        pickRootContainer.assertIsDisplayed()
    }

    fun assertPickTitleEquals(text: String) {
        pickTitle.assertTextEquals(text)
    }

    fun assertPickIntroEquals(text: String) {
        pickIntro.assertTextEquals(text)
    }

    fun assertPickHeadingEquals(text: String) {
        pickHeading.assertTextEquals(text)
    }

    fun assertPickCloseDescriptionEquals(text: String) {
        pickCloseButton.assertContentDescriptionEquals(text)
    }

    fun clickPickCloseButton() {
        pickCloseButton.click()
    }

    fun clickPickCodesItem() {
        pickCodesItem.click()
    }

    fun assertPickCodesItemContains(text: String) {
        pickCodesItem.assertTextContains(text)
    }

    fun clickPickSingleItem() {
        pickSingleItem.click()
    }

    fun assertPickSingleItemContains(text: String) {
        pickSingleItem.assertTextContains(text)
    }

    fun clickPickFileItem() {
        pickFileItem.click()
    }

    fun assertPickFileItemContains(text: String) {
        pickFileItem.assertTextContains(text)
    }

    fun assertChooseIsDisplayed() {
        chooseRootContainer.assertIsDisplayed()
    }

    fun assertChooseDoesNotExist() {
        chooseRootContainer.assertDoesNotExist()
    }

    fun assertChooseTitleEquals(text: String) {
        chooseTitle.assertTextEquals(text)
    }

    fun assertChooseBackDescriptionEquals(text: String) {
        chooseBackButton.assertContentDescriptionEquals(text)
    }

    fun clickChooseBackButton() {
        chooseBackButton.click()
    }

    fun assertChooseTickedLineEquals(text: String) {
        chooseTickedLine.assertTextEquals(text)
    }

    fun assertChooseTickAllButtonTextEquals(text: String) {
        chooseTickAllButton.assertTextEquals(text)
    }

    fun clickChooseTickAllButton() {
        chooseTickAllButton.click()
    }

    fun clickChooseItem(index: Int) {
        hasTestTag(ExportTags.indexed(ExportTags.CHOOSE_ITEM_PREFIX, index)).click()
    }

    fun assertChooseItemContains(
        index: Int,
        text: String,
    ) {
        hasTestTag(
            ExportTags.indexed(ExportTags.CHOOSE_ITEM_PREFIX, index),
        ).assertTextContains(text)
    }

    fun assertChooseItemDoesNotExist(index: Int) {
        hasTestTag(ExportTags.indexed(ExportTags.CHOOSE_ITEM_PREFIX, index)).assertDoesNotExist()
    }

    fun assertUnavailableItemContains(
        index: Int,
        text: String,
    ) {
        val row = hasTestTag(ExportTags.indexed(ExportTags.CHOOSE_UNAVAILABLE_PREFIX, index))

        (row and hasAnyDescendant(hasText(text))).assertExists()
    }

    fun assertUnavailableHeadingEquals(text: String) {
        chooseUnavailableHeading.assertTextEquals(text)
    }

    fun assertUnavailableMessageEquals(text: String) {
        chooseUnavailableMessage.assertTextEquals(text)
    }

    fun assertUnavailableHeadingDoesNotExist() {
        chooseUnavailableHeading.assertDoesNotExist()
    }

    fun assertChooseShowButtonTextEquals(text: String) {
        chooseShowButton.assertTextEquals(text)
    }

    fun assertChooseShowButtonIsEnabled() {
        chooseShowButton.assertIsEnabled()
    }

    fun assertChooseShowButtonIsNotEnabled() {
        chooseShowButton.assertIsNotEnabled()
    }

    fun clickChooseShowButton() {
        chooseShowButton.click()
    }

    fun assertChooseHintEquals(text: String) {
        chooseHint.assertTextEquals(text)
    }

    fun assertChooseHintDoesNotExist() {
        chooseHint.assertDoesNotExist()
    }

    fun assertWarningIsDisplayed() {
        warningTitle.assertIsDisplayed()
    }

    fun assertWarningDoesNotExist() {
        warningTitle.assertDoesNotExist()
    }

    fun assertWarningTitleEquals(text: String) {
        warningTitle.assertTextEquals(text)
    }

    fun assertWarningMessageEquals(text: String) {
        warningMessage.assertTextEquals(text)
    }

    fun assertWarningConfirmButtonTextEquals(text: String) {
        warningConfirmButton.assertTextEquals(text)
    }

    fun assertWarningCancelButtonTextEquals(text: String) {
        warningCancelButton.assertTextEquals(text)
    }

    fun clickWarningConfirmButton() {
        warningConfirmButton.click()
    }

    fun clickWarningCancelButton() {
        warningCancelButton.click()
    }

    fun clickOutsideWarning() {
        warningScrim.clickTopCenter()
    }

    fun assertCodesIsDisplayed() {
        codesRootContainer.assertIsDisplayed()
    }

    fun assertCodesTitleEquals(text: String) {
        codesTitle.assertTextEquals(text)
    }

    fun assertCodesCloseDescriptionEquals(text: String) {
        codesCloseButton.assertContentDescriptionEquals(text)
    }

    fun clickCodesCloseButton() {
        codesCloseButton.click()
    }

    fun assertCodesPositionEquals(text: String) {
        codesPosition.assertTextEquals(text)
    }

    fun assertCodesQrIsDisplayed() {
        codesQr.assertIsDisplayed()
    }

    fun assertCodesQrExists() {
        codesQr.assertExists()
    }

    fun assertCodesAccountsEquals(text: String) {
        codesAccounts.assertTextEquals(text)
    }

    fun assertCodesHelpEquals(text: String) {
        codesHelp.assertTextEquals(text)
    }

    fun assertCodesPreviousButtonIsEnabled() {
        codesPreviousButton.assertIsEnabled()
    }

    fun assertCodesPreviousButtonIsNotEnabled() {
        codesPreviousButton.assertIsNotEnabled()
    }

    fun assertCodesPreviousButtonDoesNotExist() {
        codesPreviousButton.assertDoesNotExist()
    }

    fun clickCodesPreviousButton() {
        codesPreviousButton.click()
    }

    fun assertCodesNextButtonTextEquals(text: String) {
        codesNextButton.assertTextEquals(text)
    }

    fun assertCodesNextButtonDoesNotExist() {
        codesNextButton.assertDoesNotExist()
    }

    fun clickCodesNextButton() {
        codesNextButton.click()
    }

    fun assertCodesDoneButtonTextEquals(text: String) {
        codesDoneButton.assertTextEquals(text)
    }

    fun assertCodesDoneButtonDoesNotExist() {
        codesDoneButton.assertDoesNotExist()
    }

    fun clickCodesDoneButton() {
        codesDoneButton.click()
    }
}
