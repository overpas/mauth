package by.overpas.mauth.feature.add.importing.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasTestTag
import by.overpas.mauth.core.design.theme.FlatbirdTheme
import by.overpas.mauth.core.ui.test.CAMERA_READ_TIMEOUT_MILLIS
import by.overpas.mauth.core.ui.test.textIsNotEmpty
import by.overpas.mauth.feature.add.importing.ui.camera.ImportCameraAccessUi
import by.overpas.mauth.feature.add.importing.ui.missing.ImportMissingCodesUi
import by.overpas.mauth.feature.add.importing.ui.scanner.ImportScannerUi
import com.atiurin.ultron.core.compose.nodeinteraction.click
import com.atiurin.ultron.extensions.assertDoesNotExist
import com.atiurin.ultron.extensions.assertExists
import com.atiurin.ultron.extensions.assertIsDisplayed
import com.atiurin.ultron.extensions.assertIsEnabled
import com.atiurin.ultron.extensions.assertIsNotEnabled
import com.atiurin.ultron.extensions.assertTextEquals
import com.atiurin.ultron.extensions.click
import com.atiurin.ultron.extensions.withAssertion
import com.atiurin.ultron.extensions.withTimeout

object ImportPage {

    private val pickRootContainer = hasTestTag(ImportTags.PICK_ROOT_CONTAINER)
    private val pickCloseButton = hasTestTag(ImportTags.PICK_CLOSE_BUTTON)
    private val pickTitle = hasTestTag(ImportTags.PICK_TITLE)
    private val pickGoogleItem = hasTestTag(ImportTags.PICK_GOOGLE_ITEM)
    private val pickScanQrButton = hasTestTag(ImportTags.PICK_SCAN_QR_BUTTON)
    private val pickEnterManuallyButton = hasTestTag(ImportTags.PICK_ENTER_MANUALLY_BUTTON)
    private val pickNote = hasTestTag(ImportTags.PICK_NOTE)
    private val stepsRootContainer = hasTestTag(ImportTags.STEPS_ROOT_CONTAINER)
    private val stepsBackButton = hasTestTag(ImportTags.STEPS_BACK_BUTTON)
    private val stepsNote = hasTestTag(ImportTags.STEPS_NOTE)
    private val stepsScanButton = hasTestTag(ImportTags.STEPS_SCAN_BUTTON)
    private val scannerRootContainer = hasTestTag(ImportTags.SCANNER_ROOT_CONTAINER)
    private val scannerCloseButton = hasTestTag(ImportTags.SCANNER_CLOSE_BUTTON)
    private val scannerTitle = hasTestTag(ImportTags.SCANNER_TITLE)
    private val scannerHint = hasTestTag(ImportTags.SCANNER_HINT)
    private val scannerNotice = hasTestTag(ImportTags.SCANNER_NOTICE)
    private val scannerProgressTitle = hasTestTag(ImportTags.SCANNER_PROGRESS_TITLE)
    private val scannerProgressAccounts = hasTestTag(ImportTags.SCANNER_PROGRESS_ACCOUNTS)
    private val scannerStopButton = hasTestTag(ImportTags.SCANNER_STOP_BUTTON)
    private val missingTitle = hasTestTag(ImportTags.MISSING_TITLE)
    private val missingMessage = hasTestTag(ImportTags.MISSING_MESSAGE)
    private val missingScanButton = hasTestTag(ImportTags.MISSING_SCAN_BUTTON)
    private val missingReviewButton = hasTestTag(ImportTags.MISSING_REVIEW_BUTTON)
    private val missingCancelButton = hasTestTag(ImportTags.MISSING_CANCEL_BUTTON)
    private val reviewRootContainer = hasTestTag(ImportTags.REVIEW_ROOT_CONTAINER)
    private val reviewBackButton = hasTestTag(ImportTags.REVIEW_BACK_BUTTON)
    private val reviewHeading = hasTestTag(ImportTags.REVIEW_HEADING)
    private val reviewTickedLine = hasTestTag(ImportTags.REVIEW_TICKED_LINE)
    private val reviewTickAllButton = hasTestTag(ImportTags.REVIEW_TICK_ALL_BUTTON)
    private val reviewImportButton = hasTestTag(ImportTags.REVIEW_IMPORT_BUTTON)
    private val reviewHint = hasTestTag(ImportTags.REVIEW_HINT)
    private val reviewError = hasTestTag(ImportTags.REVIEW_ERROR)
    private val cameraRationaleTitle = hasTestTag(ImportTags.CAMERA_RATIONALE_TITLE)
    private val cameraRationaleConfirmButton = hasTestTag(
        ImportTags.CAMERA_RATIONALE_CONFIRM_BUTTON,
    )
    private val cameraOffTitle = hasTestTag(ImportTags.CAMERA_OFF_TITLE)
    private val cameraOffManualButton = hasTestTag(ImportTags.CAMERA_OFF_MANUAL_BUTTON)

    @OptIn(ExperimentalTestApi::class)
    fun ComposeUiTest.setContent(screen: ImportScreen) {
        setContent {
            FlatbirdTheme {
                ImportUi(
                    component = screen.component,
                    scanner = { scannerModifier ->
                        ImportScannerUi(component = screen.scanner, modifier = scannerModifier)
                    },
                    sheets = {
                        ImportCameraAccessUi(component = screen.cameraAccess)
                        ImportMissingCodesUi(component = screen.scanner)
                    },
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

    fun assertPickNoteEquals(text: String) {
        pickNote.assertTextEquals(text)
    }

    fun clickPickCloseButton() {
        pickCloseButton.click()
    }

    fun clickPickGoogleItem(assertion: () -> Unit = {}) {
        pickGoogleItem.withAssertion(block = assertion).click()
    }

    fun clickPickScanQrButton() {
        pickScanQrButton.click()
    }

    fun assertPickScanQrButtonTextEquals(text: String) {
        pickScanQrButton.assertTextEquals(text)
    }

    fun clickPickEnterManuallyButton() {
        pickEnterManuallyButton.click()
    }

    fun assertPickEnterManuallyButtonTextEquals(text: String) {
        pickEnterManuallyButton.assertTextEquals(text)
    }

    fun assertStepsAreDisplayed() {
        stepsRootContainer.assertIsDisplayed()
    }

    fun assertStepsNoteEquals(text: String) {
        stepsNote.assertTextEquals(text)
    }

    fun assertStepsScanButtonTextEquals(text: String) {
        stepsScanButton.assertTextEquals(text)
    }

    fun clickStepsBackButton() {
        stepsBackButton.click()
    }

    fun clickStepsScanButton(assertion: () -> Unit = {}) {
        stepsScanButton.withAssertion(block = assertion).click()
    }

    fun assertScannerIsDisplayed() {
        scannerRootContainer.assertIsDisplayed()
    }

    fun assertScannerTitleEquals(text: String) {
        scannerTitle.assertTextEquals(text)
    }

    fun assertScannerHintEquals(text: String) {
        scannerHint.assertTextEquals(text)
    }

    fun assertScannerNoticeEquals(text: String) {
        scannerNotice.withTimeout(CAMERA_READ_TIMEOUT_MILLIS).assertTextEquals(text)
    }

    fun assertScannerNoticeIsNotEmpty() {
        (scannerNotice and textIsNotEmpty()).withTimeout(CAMERA_READ_TIMEOUT_MILLIS).assertExists()
    }

    fun assertScannerProgressIsNotEmptyAfterCodeRead() {
        (scannerProgressTitle and textIsNotEmpty())
            .withTimeout(CAMERA_READ_TIMEOUT_MILLIS)
            .assertExists()
    }

    fun assertScannerProgressTitleEquals(text: String) {
        scannerProgressTitle.assertTextEquals(text)
    }

    fun assertScannerProgressAccountsEquals(text: String) {
        scannerProgressAccounts.assertTextEquals(text)
    }

    fun assertScannerStopButtonDoesNotExist() {
        scannerStopButton.assertDoesNotExist()
    }

    fun clickScannerCloseButton() {
        scannerCloseButton.click()
    }

    fun clickScannerStopButton() {
        scannerStopButton.click()
    }

    fun assertMissingTitleEquals(text: String) {
        missingTitle.assertTextEquals(text)
    }

    fun assertMissingMessageEquals(text: String) {
        missingMessage.assertTextEquals(text)
    }

    fun assertMissingScanButtonTextEquals(text: String) {
        missingScanButton.assertTextEquals(text)
    }

    fun assertMissingReviewButtonTextEquals(text: String) {
        missingReviewButton.assertTextEquals(text)
    }

    fun assertMissingSheetDoesNotExist() {
        missingTitle.assertDoesNotExist()
    }

    fun clickMissingScanButton() {
        missingScanButton.click()
    }

    fun clickMissingReviewButton() {
        missingReviewButton.click()
    }

    fun clickMissingCancelButton() {
        missingCancelButton.click()
    }

    fun assertMissingCancelButtonTextEquals(text: String) {
        missingCancelButton.assertTextEquals(text)
    }

    fun assertReviewIsDisplayedAfterCodeRead() {
        reviewRootContainer.withTimeout(CAMERA_READ_TIMEOUT_MILLIS).assertIsDisplayed()
    }

    fun assertReviewHeadingEquals(text: String) {
        reviewHeading.assertTextEquals(text)
    }

    fun assertReviewTickedLineEquals(text: String) {
        reviewTickedLine.assertTextEquals(text)
    }

    fun assertReviewTickAllButtonTextEquals(text: String) {
        reviewTickAllButton.assertTextEquals(text)
    }

    fun assertReviewSkippedItemExists(index: Int) {
        hasTestTag(ImportTags.reviewItem(ImportTags.REVIEW_SKIPPED_SECTION, index)).assertExists()
    }

    fun assertReviewUnsupportedItemExists(index: Int) {
        hasTestTag(
            ImportTags.reviewItem(ImportTags.REVIEW_UNSUPPORTED_SECTION, index),
        ).assertExists()
    }

    fun assertReviewImportButtonTextEquals(text: String) {
        reviewImportButton.assertTextEquals(text)
    }

    fun assertReviewImportButtonIsEnabled() {
        reviewImportButton.assertIsEnabled()
    }

    fun assertReviewImportButtonIsNotEnabled() {
        reviewImportButton.assertIsNotEnabled()
    }

    fun assertReviewHintEquals(text: String) {
        reviewHint.assertTextEquals(text)
    }

    fun assertReviewErrorEquals(text: String) {
        reviewError.assertTextEquals(text)
    }

    fun clickReviewBackButton() {
        reviewBackButton.click()
    }

    fun clickReviewItem(index: Int) {
        hasTestTag(ImportTags.reviewItem(ImportTags.REVIEW_NEW_SECTION, index)).click()
    }

    fun clickReviewTickAllButton() {
        reviewTickAllButton.click()
    }

    fun clickReviewImportButton(assertion: () -> Unit = {}) {
        reviewImportButton.withAssertion(block = assertion).click()
    }

    fun assertCameraRationaleIsDisplayed() {
        cameraRationaleTitle.assertIsDisplayed()
    }

    fun clickCameraRationaleConfirmButton() {
        cameraRationaleConfirmButton.click()
    }

    fun assertCameraOffIsDisplayed() {
        cameraOffTitle.assertIsDisplayed()
    }

    fun clickCameraOffManualButton() {
        cameraOffManualButton.click()
    }
}
