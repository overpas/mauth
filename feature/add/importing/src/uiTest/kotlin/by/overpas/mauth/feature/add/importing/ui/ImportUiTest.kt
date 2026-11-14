package by.overpas.mauth.feature.add.importing.ui

import androidx.compose.ui.test.ExperimentalTestApi
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.platform.CameraAccessStatus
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

                assertPickTitleEquals("Import accounts")
            }
        }

    @Test
    fun pickNoteTellsThatNothingIsKept() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)

                assertPickNoteEquals(
                    "Imports happen on this phone. mAuth reads the codes, and keeps no copy of " +
                        "them.",
                )
            }
        }

    @Test
    fun pickOffersTheTwoOtherWays() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)

                assertPickScanQrButtonTextEquals("Scan QR code")
                assertPickEnterManuallyButtonTextEquals("Enter manually")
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
                    "Only one phone? The camera cannot see its own screen. " +
                        "Open Google Authenticator on one device and mAuth on another.",
                )
            }
        }

    @Test
    fun stepsOfferToScanTheTransferCodes() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)

                clickPickGoogleItem()

                assertStepsScanButtonTextEquals("Scan transfer codes")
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

                assertScannerTitleEquals("Scan transfer codes")
            }
        }

    @Test
    fun scannerHintIsDisplayed() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()

                clickStepsScanButton()

                assertScannerHintEquals(
                    "Point the camera at the transfer code in Google Authenticator.",
                )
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

                assertScannerNoticeEquals("The camera can't start. Close other apps that use it.")
                screen.scanner.onCodeRead(firstOfTwoText)

                assertScannerNoticeEquals(
                    "Code 1 of 2 read: 2 accounts. Now show the next code in Google Authenticator.",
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

                assertScannerProgressTitleEquals("1 of 2 codes read")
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

                assertScannerProgressAccountsEquals("2 accounts so far")
            }
        }

    @Test
    fun scannerWarnsAboutOtherText() =
        runUltronUiTest {
            with(ImportPage) {
                setContent(screen)
                clickPickGoogleItem()
                clickStepsScanButton()

                assertScannerNoticeEquals("The camera can't start. Close other apps that use it.")
                screen.scanner.onCodeRead("hello")

                assertScannerNoticeEquals(
                    "This is not a transfer code. " +
                        "Scan the code that Google Authenticator shows after Export accounts.",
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

                assertMissingTitleEquals("A transfer code is not scanned")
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
                    "Google Authenticator made 2 codes. You scanned 1 of them, with 2 accounts. " +
                        "The accounts on code 2 will not be imported.",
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

                assertMissingScanButtonTextEquals("Scan code 2")
                assertMissingReviewButtonTextEquals("Review the 2 found")
                assertMissingCancelButtonTextEquals("Cancel import")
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

                assertReviewHeadingEquals("2 accounts found in Google Authenticator")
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

                assertReviewHeadingEquals("4 accounts found in Google Authenticator")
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

                assertReviewTickedLineEquals("3 of 3 new accounts ticked")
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

                assertReviewTickAllButtonTextEquals("Untick all")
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

                assertReviewImportButtonTextEquals("Import 3 accounts")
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

                assertReviewTickedLineEquals("2 of 3 new accounts ticked")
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

                assertReviewHintEquals("Tick at least one account")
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

                assertReviewErrorEquals("Couldn't import the accounts. Try again.")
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

                assertReviewHeadingEquals("4 accounts found in Google Authenticator")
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
