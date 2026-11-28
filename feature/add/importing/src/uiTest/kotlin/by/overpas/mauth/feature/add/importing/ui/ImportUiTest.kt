package by.overpas.mauth.feature.add.importing.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.platform.CameraAccessStatus
import by.overpas.mauth.core.strings.Res
import by.overpas.mauth.core.strings.import_missing_cancel_label
import by.overpas.mauth.core.strings.import_missing_message
import by.overpas.mauth.core.strings.import_missing_review_label
import by.overpas.mauth.core.strings.import_missing_scan_label
import by.overpas.mauth.core.strings.import_missing_title
import by.overpas.mauth.core.strings.import_pick_manual_label
import by.overpas.mauth.core.strings.import_pick_note
import by.overpas.mauth.core.strings.import_pick_scan_label
import by.overpas.mauth.core.strings.import_pick_title
import by.overpas.mauth.core.strings.import_review_error_message
import by.overpas.mauth.core.strings.import_review_error_title
import by.overpas.mauth.core.strings.import_review_heading
import by.overpas.mauth.core.strings.import_review_hint
import by.overpas.mauth.core.strings.import_review_import_label
import by.overpas.mauth.core.strings.import_review_ticked_line
import by.overpas.mauth.core.strings.import_review_untick_all_label
import by.overpas.mauth.core.strings.import_scanner_hint
import by.overpas.mauth.core.strings.import_scanner_notice_camera_error_message
import by.overpas.mauth.core.strings.import_scanner_notice_camera_error_title
import by.overpas.mauth.core.strings.import_scanner_notice_code_read_message
import by.overpas.mauth.core.strings.import_scanner_notice_code_read_title
import by.overpas.mauth.core.strings.import_scanner_notice_not_transfer_message
import by.overpas.mauth.core.strings.import_scanner_notice_not_transfer_title
import by.overpas.mauth.core.strings.import_scanner_progress_accounts
import by.overpas.mauth.core.strings.import_scanner_progress_title
import by.overpas.mauth.core.strings.import_scanner_title
import by.overpas.mauth.core.strings.import_steps_note_message
import by.overpas.mauth.core.strings.import_steps_note_title
import by.overpas.mauth.core.strings.import_steps_scan_label
import by.overpas.mauth.core.ui.test.ComposeUiTestBase
import by.overpas.mauth.feature.add.importing.FakeCameraAccess
import by.overpas.mauth.feature.add.importing.FakeImportAppDependencies
import by.overpas.mauth.feature.add.importing.FakeImportNavigator
import by.overpas.mauth.feature.add.importing.FakeImportRootDependencies
import by.overpas.mauth.feature.add.importing.FakeOtpDb
import by.overpas.mauth.feature.add.importing.ImportScreenFactory
import by.overpas.mauth.feature.add.importing.di.ImportGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.atiurin.ultron.core.compose.runUltronUiTest
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import org.jetbrains.compose.resources.getPluralString
import org.jetbrains.compose.resources.getString
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalTestApi::class, ExperimentalCoroutinesApi::class)
class ImportUiTest : ComposeUiTestBase() {

    private val firstOfTwoText = "otpauth-migration://offline?data=" +
        "CiAKCkFBQUFBQUFBQUESBWFsaWNlGgVBbHBoYSABKAEwAgodCgpCQkJCQkJCQkJCEgNib2IaBEJldGEgASgBMAIQ" +
        "ARgCKIkG"
    private val singleText = "otpauth-migration://offline?data=" +
        "CiAKCkFBQUFBQUFBQUESBWFsaWNlGgVBbHBoYSABKAEwAgodCgpCQkJCQkJCQkJCEgNib2IaBEJldGEgASgCMAIK" +
        "IgoKQ0NDQ0NDQ0ND" +
        "QxIFY2Fyb2waBUdhbW1hIAEoATABOAMKHwoKRERERERERERERBIEZGF2ZRoFRGVsdGEgBCgBMAIQARgBKKsE"
    private val otpDb = FakeOtpDb()
    private val navigator = FakeImportNavigator()
    private val testDispatcher = UnconfinedTestDispatcher(TestCoroutineScheduler())
    private val screen = ImportScreenFactory(
        createGraphFactory<ImportGraph.Factory>()
            .create(
                dependencies = FakeImportAppDependencies(
                    mainDispatcher = testDispatcher,
                    computationDispatcher = testDispatcher,
                    otpDb = otpDb,
                ),
                rootDependencies = FakeImportRootDependencies(importNavigator = navigator),
            ),
    ).create(
        DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
    )

    @Test
    fun pickTitleIsDisplayed() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)

                assertPickTitleEquals(getString(Res.string.import_pick_title))
            }
        }

    @Test
    fun pickNoteTellsThatNothingIsKept() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)

                assertPickNoteEquals(getString(Res.string.import_pick_note))
            }
        }

    @Test
    fun pickOffersTheTwoOtherWays() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)

                assertPickScanQrButtonTextEquals(getString(Res.string.import_pick_scan_label))
                assertPickEnterManuallyButtonTextEquals(
                    getString(Res.string.import_pick_manual_label),
                )
            }
        }

    @Test
    fun closeButtonReportsToTheNavigator() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)

                clickPickCloseButton()
                waitUntil { navigator.closedCount == 1 }

                assertEquals(1, navigator.closedCount)
            }
        }

    @Test
    fun googleItemOpensTheSteps() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)

                clickPickGoogleItem()

                assertStepsNoteEquals(
                    getString(Res.string.import_steps_note_title) +
                        " " +
                        getString(Res.string.import_steps_note_message),
                )
            }
        }

    @Test
    fun stepsOfferToScanTheTransferCodes() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)

                clickPickGoogleItem()

                assertStepsScanButtonTextEquals(getString(Res.string.import_steps_scan_label))
            }
        }

    @Test
    fun backFromTheStepsReturnsToTheChoice() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()

                clickStepsBackButton()

                assertPickIsDisplayed()
            }
        }

    @Test
    fun scanButtonOpensTheScanner() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()

                clickStepsScanButton()

                assertScannerTitleEquals(getString(Res.string.import_scanner_title))
            }
        }

    @Test
    fun scannerHintIsDisplayed() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()

                clickStepsScanButton()

                assertScannerHintEquals(getString(Res.string.import_scanner_hint))
            }
        }

    @Test
    fun scannerShowsNoProgressBeforeTheFirstCode() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()

                clickStepsScanButton()

                assertScannerStopButtonDoesNotExist()
            }
        }

    @Test
    fun scannerShowsTheNoticeOfAReadCode() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()

                assertScannerNoticeEquals(
                    getString(Res.string.import_scanner_notice_camera_error_title) +
                        " " +
                        getString(Res.string.import_scanner_notice_camera_error_message),
                )
                screen.scanner.onCodeRead(firstOfTwoText)

                assertScannerNoticeEquals(
                    getPluralString(
                        Res.plurals.import_scanner_notice_code_read_title,
                        2,
                        1,
                        2,
                        2,
                    ) +
                        " " +
                        getString(Res.string.import_scanner_notice_code_read_message),
                )
            }
        }

    @Test
    fun scannerShowsTheProgressAfterTheFirstCode() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()

                screen.scanner.onCodeRead(firstOfTwoText)

                assertScannerProgressTitleEquals(
                    getString(Res.string.import_scanner_progress_title, 1, 2),
                )
            }
        }

    @Test
    fun scannerShowsTheAccountsFoundSoFar() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()

                screen.scanner.onCodeRead(firstOfTwoText)

                assertScannerProgressAccountsEquals(
                    getPluralString(Res.plurals.import_scanner_progress_accounts, 2, 2),
                )
            }
        }

    @Test
    fun scannerWarnsAboutOtherText() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()

                assertScannerNoticeEquals(
                    getString(Res.string.import_scanner_notice_camera_error_title) +
                        " " +
                        getString(Res.string.import_scanner_notice_camera_error_message),
                )
                screen.scanner.onCodeRead("hello")

                assertScannerNoticeEquals(
                    getString(Res.string.import_scanner_notice_not_transfer_title) +
                        " " +
                        getString(Res.string.import_scanner_notice_not_transfer_message),
                )
            }
        }

    @Test
    fun closeWithNoCodeReadReturnsToTheSteps() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()

                clickScannerCloseButton()

                assertStepsAreDisplayed()
            }
        }

    @Test
    fun closeWithACodeMissingShowsTheSheet() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()
                screen.scanner.onCodeRead(firstOfTwoText)

                clickScannerStopButton()

                assertMissingTitleEquals(getPluralString(Res.plurals.import_missing_title, 1, 1))
            }
        }

    @Test
    fun sheetTellsWhichCodeIsMissing() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()
                screen.scanner.onCodeRead(firstOfTwoText)

                clickScannerStopButton()

                assertMissingMessageEquals(
                    getPluralString(Res.plurals.import_missing_message, 1, 2, 1, 2, "2"),
                )
            }
        }

    @Test
    fun sheetOffersThreeWaysOut() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()
                screen.scanner.onCodeRead(firstOfTwoText)

                clickScannerStopButton()

                assertMissingScanButtonTextEquals(
                    getString(Res.string.import_missing_scan_label, 2),
                )
                assertMissingReviewButtonTextEquals(
                    getString(Res.string.import_missing_review_label, 2),
                )
                assertMissingCancelButtonTextEquals(
                    getString(Res.string.import_missing_cancel_label),
                )
            }
        }

    @Test
    fun scanTheMissingCodeClosesTheSheet() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()
                screen.scanner.onCodeRead(firstOfTwoText)
                clickScannerStopButton()

                clickMissingScanButton()

                assertMissingSheetDoesNotExist()
            }
        }

    @Test
    fun cancelImportReportsToTheNavigator() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()
                screen.scanner.onCodeRead(firstOfTwoText)
                clickScannerStopButton()

                clickMissingCancelButton()
                waitUntil { navigator.closedCount == 1 }

                assertEquals(1, navigator.closedCount)
            }
        }

    @Test
    fun reviewOfTheFoundCodesOpensTheReview() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()
                screen.scanner.onCodeRead(firstOfTwoText)
                clickScannerStopButton()

                clickMissingReviewButton()

                assertReviewHeadingEquals(getPluralString(Res.plurals.import_review_heading, 2, 2))
            }
        }

    @Test
    fun lastCodeOpensTheReview() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()

                screen.scanner.onCodeRead(singleText)

                assertReviewHeadingEquals(getPluralString(Res.plurals.import_review_heading, 4, 4))
            }
        }

    @Test
    fun reviewShowsHowManyAccountsAreTicked() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()

                screen.scanner.onCodeRead(singleText)

                assertReviewTickedLineEquals(getString(Res.string.import_review_ticked_line, 3, 3))
            }
        }

    @Test
    fun reviewOffersToUntickAll() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()

                screen.scanner.onCodeRead(singleText)

                assertReviewTickAllButtonTextEquals(
                    getString(Res.string.import_review_untick_all_label),
                )
            }
        }

    @Test
    fun reviewListsTheAccountsThatCannotBeImported() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()

                screen.scanner.onCodeRead(singleText)

                assertReviewUnsupportedItemExists(0)
            }
        }

    @Test
    fun importButtonNamesTheTickedAccounts() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()

                screen.scanner.onCodeRead(singleText)

                assertReviewImportButtonTextEquals(
                    getPluralString(Res.plurals.import_review_import_label, 3, 3),
                )
            }
        }

    @Test
    fun clickOnARowUnticksIt() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()
                screen.scanner.onCodeRead(singleText)

                clickReviewItem(0)

                assertReviewTickedLineEquals(getString(Res.string.import_review_ticked_line, 2, 3))
            }
        }

    @Test
    fun importButtonIsDisabledWithoutATick() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()
                screen.scanner.onCodeRead(singleText)

                clickReviewTickAllButton()

                assertReviewImportButtonIsNotEnabled()
            }
        }

    @Test
    fun hintAsksForATickWithoutATick() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()
                screen.scanner.onCodeRead(singleText)

                clickReviewTickAllButton()

                assertReviewHintEquals(getString(Res.string.import_review_hint))
            }
        }

    @Test
    fun importButtonReportsTheCountToTheNavigator() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()
                screen.scanner.onCodeRead(singleText)

                clickReviewImportButton()
                waitUntil { navigator.importedCounts.isNotEmpty() }

                assertEquals(listOf(3), navigator.importedCounts)
            }
        }

    @Test
    fun failedImportShowsTheWarning() =
        runUltronUiTest {
            otpDb.rejectInserts()
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()
                screen.scanner.onCodeRead(singleText)

                clickReviewImportButton()

                assertReviewErrorEquals(
                    getString(Res.string.import_review_error_title) +
                        " " +
                        getString(Res.string.import_review_error_message),
                )
            }
        }

    @Test
    fun backFromTheReviewReturnsToTheSteps() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()
                screen.scanner.onCodeRead(singleText)

                clickReviewBackButton()

                assertStepsAreDisplayed()
            }
        }

    @Test
    fun stopAfterReturningFromTheReviewOpensTheReview() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()
                screen.scanner.onCodeRead(singleText)
                clickReviewBackButton()
                clickStepsScanButton()

                clickScannerStopButton()

                assertReviewHeadingEquals(getPluralString(Res.plurals.import_review_heading, 4, 4))
            }
        }

    @Test
    fun scanQrButtonReportsToTheNavigator() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)

                clickPickScanQrButton()
                waitUntil { navigator.navigatedToScanCount == 1 }

                assertEquals(1, navigator.navigatedToScanCount)
            }
        }

    @Test
    fun enterManuallyButtonReportsToTheNavigator() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)

                clickPickEnterManuallyButton()
                waitUntil { navigator.navigatedToAddManuallyCount == 1 }

                assertEquals(1, navigator.navigatedToAddManuallyCount)
            }
        }

    @Test
    fun scanButtonAsksForCameraAccessFirst() =
        runUltronUiTest {
            val notAskedScreen = ImportScreenFactory(
                createGraphFactory<ImportGraph.Factory>()
                    .create(
                        dependencies = FakeImportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = otpDb,
                            cameraAccess = FakeCameraAccess(
                                currentStatus = CameraAccessStatus.NotAsked,
                            ),
                        ),
                        rootDependencies = FakeImportRootDependencies(importNavigator = navigator),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )
            with(ImportPage) {
                setContent(notAskedScreen)
                clickPickGoogleItem()

                clickStepsScanButton()

                assertCameraRationaleIsDisplayed()
            }
        }

    @Test
    fun useTheCameraMarksTheCameraAsAsked() =
        runUltronUiTest {
            val cameraAccess = FakeCameraAccess(currentStatus = CameraAccessStatus.NotAsked)
            val notAskedScreen = ImportScreenFactory(
                createGraphFactory<ImportGraph.Factory>()
                    .create(
                        dependencies = FakeImportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = otpDb,
                            cameraAccess = cameraAccess,
                        ),
                        rootDependencies = FakeImportRootDependencies(importNavigator = navigator),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )
            with(ImportPage) {
                setContent(notAskedScreen)
                clickPickGoogleItem()
                clickStepsScanButton()

                clickCameraRationaleConfirmButton()
                waitUntil { cameraAccess.askedCount > 0 }

                assertEquals(1, cameraAccess.askedCount)
            }
        }

    @Test
    fun cameraOffSheetOffersManualEntry() =
        runUltronUiTest {
            val deniedScreen = ImportScreenFactory(
                createGraphFactory<ImportGraph.Factory>()
                    .create(
                        dependencies = FakeImportAppDependencies(
                            mainDispatcher = testDispatcher,
                            computationDispatcher = testDispatcher,
                            otpDb = otpDb,
                            cameraAccess = FakeCameraAccess(
                                currentStatus = CameraAccessStatus.Denied,
                            ),
                        ),
                        rootDependencies = FakeImportRootDependencies(importNavigator = navigator),
                    ),
            ).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )
            with(ImportPage) {
                setContent(deniedScreen)
                clickPickGoogleItem()
                clickStepsScanButton()

                assertCameraOffIsDisplayed()
                clickCameraOffManualButton()
                waitUntil { navigator.navigatedToAddManuallyCount == 1 }

                assertEquals(1, navigator.navigatedToAddManuallyCount)
            }
        }

    @Test
    fun reviewListsTheAccountsAlreadyInMAuth() =
        runUltronUiTest {
            otpDb.add(
                OtpInfo(
                    id = "known",
                    name = "alice",
                    issuer = "Alpha",
                    config = TotpConfig(
                        hashingAlgorithm = HashingAlgorithm.SHA1,
                        digits = 6,
                        secret = Secret("AAAAAAAAAA".encodeToByteArray()),
                        period = 30.seconds,
                    ),
                ),
            )
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()

                screen.scanner.onCodeRead(singleText)

                assertReviewSkippedItemExists(0)
            }
        }
}
