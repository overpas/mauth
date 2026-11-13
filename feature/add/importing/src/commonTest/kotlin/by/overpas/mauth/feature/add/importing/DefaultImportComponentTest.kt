package by.overpas.mauth.feature.add.importing

import by.overpas.mauth.core.camera.access.CameraAccessStep
import by.overpas.mauth.core.otp.HashingAlgorithm
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.core.otp.Secret
import by.overpas.mauth.core.otp.TotpConfig
import by.overpas.mauth.core.platform.CameraAccessStatus
import by.overpas.mauth.core.test.collectCurrentOnBackground
import by.overpas.mauth.feature.add.importing.di.ImportGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.backhandler.BackDispatcher
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import com.arkivanov.essenty.lifecycle.create
import com.arkivanov.essenty.lifecycle.resume
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultImportComponentTest {

    private val firstOfTwoText = "otpauth-migration://offline?data=" +
        "CiAKCkFBQUFBQUFBQUESBWFsaWNlGgVBbHBoYSABKAEwAgodCgpCQkJCQkJCQkJCEgNib2IaBEJldGEgASgBMAIQ" +
        "ARgCKIkG"
    private val secondOfTwoText = "otpauth-migration://offline?data=" +
        "CiAKCkNDQ0NDQ0NDQ0MSBWNhcm9sGgVHYW1tYSABKAEwAhABGAIgASiJBg%3D%3D"
    private val singleText = "otpauth-migration://offline?data=" +
        "CiAKCkFBQUFBQUFBQUESBWFsaWNlGgVBbHBoYSABKAEwAgodCgpCQkJCQkJCQkJCEgNib2IaBEJldGEgASgCMAIK" +
        "IgoKQ0NDQ0NDQ0ND" +
        "QxIFY2Fyb2waBUdhbW1hIAEoATABOAMKHwoKRERERERERERERBIEZGF2ZRoFRGVsdGEgBCgBMAIQARgBKKsE"
    private val aliceConfig = TotpConfig(
        hashingAlgorithm = HashingAlgorithm.SHA1,
        digits = 6,
        secret = Secret("AAAAAAAAAA".encodeToByteArray()),
        period = 30.seconds,
    )
    private val testDispatcher = StandardTestDispatcher()
    private val lifecycle = LifecycleRegistry()
    private val backDispatcher = BackDispatcher()
    private val otpDb = FakeOtpDb()
    private val cameraAccess = FakeCameraAccess()
    private val navigator = FakeImportNavigator()
    private val graph = createGraphFactory<ImportGraph.Factory>()
        .create(
            dependencies = FakeImportAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
                otpDb = otpDb,
                idGenerator = FakeIdGenerator("new_id"),
                cameraAccess = cameraAccess,
            ),
            rootDependencies = FakeImportRootDependencies(importNavigator = navigator),
        )

    private val sut: ImportComponent by lazy {
        graph.componentFactory.create(
            componentContext = DefaultComponentContext(
                lifecycle = lifecycle,
                backHandler = backDispatcher,
            ),
        )
    }

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        lifecycle.create()
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `import starts at the app choice`() {
        val expected = ImportComponent.Child.Pick

        val actual = sut.stack.value.active.instance

        assertEquals(expected, actual)
    }

    @Test
    fun `google item opens the steps`() =
        runTest(testDispatcher) {
            val expected = ImportComponent.Child.GoogleSteps

            sut.onGoogleClick()
            val actual = sut.stack.value.active.instance

            assertEquals(expected, actual)
        }

    @Test
    fun `back from the steps returns to the app choice`() =
        runTest(testDispatcher) {
            val expected = ImportComponent.Child.Pick
            sut.onGoogleClick()

            sut.onBackClick()
            val actual = sut.stack.value.active.instance

            assertEquals(expected, actual)
        }

    @Test
    fun `system back from the steps returns to the app choice`() =
        runTest(testDispatcher) {
            val expected = ImportComponent.Child.Pick
            sut.onGoogleClick()

            backDispatcher.back()
            val actual = sut.stack.value.active.instance

            assertEquals(expected, actual)
        }

    @Test
    fun `close is reported to the navigator`() =
        runTest(testDispatcher) {
            val expected = 1

            sut.onCloseClick()
            val actual = navigator.closedCount

            assertEquals(expected, actual)
        }

    @Test
    fun `enter manually is reported to the navigator`() =
        runTest(testDispatcher) {
            val expected = 1

            sut.onEnterManuallyClick()
            val actual = navigator.navigatedToAddManuallyCount

            assertEquals(expected, actual)
        }

    @Test
    fun `scan qr code with the access on is reported to the navigator`() =
        runTest(testDispatcher) {
            val expected = 1
            sut.state.collectCurrentOnBackground()

            sut.onScanQrClick()
            advanceUntilIdle()
            val actual = navigator.navigatedToScanCount

            assertEquals(expected, actual)
        }

    @Test
    fun `scan transfer codes with the access on opens the scanner`() =
        runTest(testDispatcher) {
            val expected = ImportComponent.Child.TransferScanner
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()

            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            val actual = sut.stack.value.active.instance

            assertEquals(expected, actual)
        }

    @Test
    fun `scan transfer codes before the first ask shows the rationale`() =
        runTest(testDispatcher) {
            val expected = CameraAccessStep.Rationale
            cameraAccess.currentStatus = CameraAccessStatus.NotAsked
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()

            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            val actual = sut.state.value.cameraAccessStep

            assertEquals(expected, actual)
        }

    @Test
    fun `scan transfer codes after a denial shows the camera off step`() =
        runTest(testDispatcher) {
            val expected = CameraAccessStep.Off
            cameraAccess.currentStatus = CameraAccessStatus.Denied
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()

            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            val actual = sut.state.value.cameraAccessStep

            assertEquals(expected, actual)
        }

    @Test
    fun `scanner does not open after a denial`() =
        runTest(testDispatcher) {
            val expected = ImportComponent.Child.GoogleSteps
            cameraAccess.currentStatus = CameraAccessStatus.Denied
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()

            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            val actual = sut.stack.value.active.instance

            assertEquals(expected, actual)
        }

    @Test
    fun `enter manually from the camera off step is reported to the navigator`() =
        runTest(testDispatcher) {
            val expected = 1
            cameraAccess.currentStatus = CameraAccessStatus.Denied
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()

            sut.onCameraOffManualClick()
            advanceUntilIdle()
            val actual = navigator.navigatedToAddManuallyCount

            assertEquals(expected, actual)
        }

    @Test
    fun `scanner opens after the access is granted in the prompt`() =
        runTest(testDispatcher) {
            val expected = ImportComponent.Child.TransferScanner
            cameraAccess.currentStatus = CameraAccessStatus.NotAsked
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            sut.onUseCameraClick()
            advanceUntilIdle()

            sut.onCameraAccessResult(isGranted = true)
            advanceUntilIdle()
            val actual = sut.stack.value.active.instance

            assertEquals(expected, actual)
        }

    @Test
    fun `first code of two shows its notice`() =
        runTest(testDispatcher) {
            val expected = ImportNotice.CodeRead(number = 1, total = 2, accounts = 2)
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()

            sut.onCodeRead(firstOfTwoText)
            advanceUntilIdle()
            val actual = sut.state.value.scanner.notice

            assertEquals(expected, actual)
        }

    @Test
    fun `first code of two marks one of two codes as read`() =
        runTest(testDispatcher) {
            val expected = listOf(true, false)
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()

            sut.onCodeRead(firstOfTwoText)
            advanceUntilIdle()
            val actual = sut.state.value.scanner.readMarks

            assertEquals(expected, actual)
        }

    @Test
    fun `first code of two counts its accounts`() =
        runTest(testDispatcher) {
            val expected = 2
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()

            sut.onCodeRead(firstOfTwoText)
            advanceUntilIdle()
            val actual = sut.state.value.scanner.accountsFound

            assertEquals(expected, actual)
        }

    @Test
    fun `last code opens the review`() =
        runTest(testDispatcher) {
            val expected = ImportComponent.Child.Review
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()

            sut.onCodeRead(firstOfTwoText)
            sut.onCodeRead(secondOfTwoText)
            advanceUntilIdle()
            val actual = sut.stack.value.active.instance

            assertEquals(expected, actual)
        }

    @Test
    fun `review replaces the scanner on the stack`() =
        runTest(testDispatcher) {
            val expected = listOf(
                ImportComponent.Child.Pick,
                ImportComponent.Child.GoogleSteps,
                ImportComponent.Child.Review,
            )
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()

            sut.onCodeRead(firstOfTwoText)
            sut.onCodeRead(secondOfTwoText)
            advanceUntilIdle()
            val actual = sut.stack.value
                .items
                .map { child -> child.instance }

            assertEquals(expected, actual)
        }

    @Test
    fun `export with one code opens the review at once`() =
        runTest(testDispatcher) {
            val expected = ImportComponent.Child.Review
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()

            sut.onCodeRead(singleText)
            advanceUntilIdle()
            val actual = sut.stack.value.active.instance

            assertEquals(expected, actual)
        }

    @Test
    fun `review lists the new accounts ticked`() =
        runTest(testDispatcher) {
            val expected = listOf(true, true, true)
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()

            sut.onCodeRead(singleText)
            advanceUntilIdle()
            val actual = sut.state.value.review.items
                .map(ImportReviewItem::isTicked)

            assertEquals(expected, actual)
        }

    @Test
    fun `review keeps accounts that cannot be used apart`() =
        runTest(testDispatcher) {
            val expected = listOf("dave")
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()

            sut.onCodeRead(singleText)
            advanceUntilIdle()
            val actual = sut.state.value.review.unsupported
                .map(ImportReviewItem::name)

            assertEquals(expected, actual)
        }

    @Test
    fun `review skips the account that is already stored`() =
        runTest(testDispatcher) {
            otpDb.add(OtpInfo(id = "known", name = "alice", issuer = "Alpha", config = aliceConfig))
            val expected = listOf("alice")
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()

            sut.onCodeRead(singleText)
            advanceUntilIdle()
            val actual = sut.state.value.review.skipped
                .map(ImportReviewItem::name)

            assertEquals(expected, actual)
        }

    @Test
    fun `review describes the types of the accounts`() =
        runTest(testDispatcher) {
            val expected = listOf(
                ImportAccountType(kind = OtpType.TOTP, digits = 6, periodSeconds = 30L),
                ImportAccountType(kind = OtpType.TOTP, digits = 8, periodSeconds = 30L),
                ImportAccountType(kind = OtpType.HOTP, digits = 6, periodSeconds = 0L),
            )
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()

            sut.onCodeRead(singleText)
            advanceUntilIdle()
            val actual = sut.state.value.review.items
                .map(ImportReviewItem::type)

            assertEquals(expected, actual)
        }

    @Test
    fun `review counts every found account`() =
        runTest(testDispatcher) {
            val expected = 4
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()

            sut.onCodeRead(singleText)
            advanceUntilIdle()
            val actual = sut.state.value.review.foundCount

            assertEquals(expected, actual)
        }

    @Test
    fun `unticking an account lowers the ticked count`() =
        runTest(testDispatcher) {
            val expected = 2
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            sut.onCodeRead(singleText)
            advanceUntilIdle()

            sut.onTickClick(0)
            advanceUntilIdle()
            val actual = sut.state.value.review.tickedCount

            assertEquals(expected, actual)
        }

    @Test
    fun `unticking all accounts disables the import`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            sut.onCodeRead(singleText)
            advanceUntilIdle()

            sut.onTickAllClick()
            advanceUntilIdle()
            val isImportEnabled = sut.state.value.review.isImportEnabled

            assertFalse(isImportEnabled)
        }

    @Test
    fun `import stores the ticked accounts`() =
        runTest(testDispatcher) {
            val expected = listOf("alice", "bob", "carol")
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            sut.onCodeRead(singleText)
            advanceUntilIdle()

            sut.onConfirmClick()
            advanceUntilIdle()
            val actual = otpDb.otpInfos.map(OtpInfo::name)

            assertEquals(expected, actual)
        }

    @Test
    fun `import reports the count to the navigator`() =
        runTest(testDispatcher) {
            val expected = listOf(3)
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            sut.onCodeRead(singleText)
            advanceUntilIdle()

            sut.onConfirmClick()
            advanceUntilIdle()
            val actual = navigator.importedCounts

            assertEquals(expected, actual)
        }

    @Test
    fun `failed import keeps the ticks`() =
        runTest(testDispatcher) {
            otpDb.rejectInserts()
            val expected = 3
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            sut.onCodeRead(singleText)
            advanceUntilIdle()

            sut.onConfirmClick()
            advanceUntilIdle()
            val actual = sut.state.value.review.tickedCount

            assertEquals(expected, actual)
        }

    @Test
    fun `failed import shows the failure`() =
        runTest(testDispatcher) {
            otpDb.rejectInserts()
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            sut.onCodeRead(singleText)
            advanceUntilIdle()

            sut.onConfirmClick()
            advanceUntilIdle()
            val hasFailed = sut.state.value.review.hasFailed

            assertTrue(hasFailed)
        }

    @Test
    fun `failed import adds no account`() =
        runTest(testDispatcher) {
            otpDb.rejectInserts()
            val expected = emptyList<OtpInfo>()
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            sut.onCodeRead(singleText)
            advanceUntilIdle()

            sut.onConfirmClick()
            advanceUntilIdle()
            val actual = otpDb.otpInfos

            assertEquals(expected, actual)
        }

    @Test
    fun `back from the review returns to the steps`() =
        runTest(testDispatcher) {
            val expected = ImportComponent.Child.GoogleSteps
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            sut.onCodeRead(singleText)
            advanceUntilIdle()

            sut.onBackClick()
            val actual = sut.stack.value.active.instance

            assertEquals(expected, actual)
        }

    @Test
    fun `stop scanning with no code read returns to the steps`() =
        runTest(testDispatcher) {
            val expected = ImportComponent.Child.GoogleSteps
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()

            sut.onStopScanningClick()
            advanceUntilIdle()
            val actual = sut.stack.value.active.instance

            assertEquals(expected, actual)
        }

    @Test
    fun `system back in the scanner with no code read returns to the steps`() =
        runTest(testDispatcher) {
            val expected = ImportComponent.Child.GoogleSteps
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()

            backDispatcher.back()
            advanceUntilIdle()
            val actual = sut.stack.value.active.instance

            assertEquals(expected, actual)
        }

    @Test
    fun `stop scanning with a code missing shows the missing codes`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            sut.onCodeRead(firstOfTwoText)
            advanceUntilIdle()

            sut.onStopScanningClick()
            advanceUntilIdle()
            val isShown = sut.state.value.isMissingCodesShown

            assertTrue(isShown)
        }

    @Test
    fun `stop scanning with a code missing lists the missing number`() =
        runTest(testDispatcher) {
            val expected = listOf(2)
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            sut.onCodeRead(firstOfTwoText)
            advanceUntilIdle()

            sut.onStopScanningClick()
            advanceUntilIdle()
            val actual = sut.state.value.scanner.missingNumbers

            assertEquals(expected, actual)
        }

    @Test
    fun `scan the missing code hides the missing codes and keeps the scanner`() =
        runTest(testDispatcher) {
            val expected = ImportComponent.Child.TransferScanner
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            sut.onCodeRead(firstOfTwoText)
            sut.onStopScanningClick()
            advanceUntilIdle()

            sut.onScanMissingClick()
            advanceUntilIdle()
            val actual = sut.stack.value.active.instance

            assertEquals(expected, actual)
        }

    @Test
    fun `scan the missing code hides the missing codes`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            sut.onCodeRead(firstOfTwoText)
            sut.onStopScanningClick()
            advanceUntilIdle()

            sut.onScanMissingClick()
            advanceUntilIdle()
            val isShown = sut.state.value.isMissingCodesShown

            assertFalse(isShown)
        }

    @Test
    fun `review of the found codes opens the review`() =
        runTest(testDispatcher) {
            val expected = ImportComponent.Child.Review
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            sut.onCodeRead(firstOfTwoText)
            sut.onStopScanningClick()
            advanceUntilIdle()

            sut.onReviewFoundClick()
            advanceUntilIdle()
            val actual = sut.stack.value.active.instance

            assertEquals(expected, actual)
        }

    @Test
    fun `cancel import closes the import`() =
        runTest(testDispatcher) {
            val expected = 1
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            sut.onCodeRead(firstOfTwoText)
            sut.onStopScanningClick()
            advanceUntilIdle()

            sut.onCancelClick()
            advanceUntilIdle()
            val actual = navigator.closedCount

            assertEquals(expected, actual)
        }

    @Test
    fun `cancel import forgets the read codes`() =
        runTest(testDispatcher) {
            val expected = ImportScannerState()
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            sut.onCodeRead(firstOfTwoText)
            sut.onStopScanningClick()
            advanceUntilIdle()

            sut.onCancelClick()
            advanceUntilIdle()
            val actual = sut.state.value.scanner

            assertEquals(expected, actual)
        }

    @Test
    fun `read codes stay after a return to the steps`() =
        runTest(testDispatcher) {
            val expected = listOf(true, false)
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            sut.onCodeRead(firstOfTwoText)
            advanceUntilIdle()
            sut.onBackClick()

            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            val actual = sut.state.value.scanner.readMarks

            assertEquals(expected, actual)
        }

    @Test
    fun `scanner closes on resume when the camera access is off`() =
        runTest(testDispatcher) {
            val expected = ImportComponent.Child.GoogleSteps
            sut.state.collectCurrentOnBackground()
            sut.onGoogleClick()
            sut.onScanTransferCodesClick()
            advanceUntilIdle()
            cameraAccess.currentStatus = CameraAccessStatus.Denied

            lifecycle.resume()
            advanceUntilIdle()
            val actual = sut.stack.value.active.instance

            assertEquals(expected, actual)
        }

    @Test
    fun `camera error shows its notice`() =
        runTest(testDispatcher) {
            val expected = ImportNotice.CameraError
            sut.state.collectCurrentOnBackground()

            sut.onCameraError()
            advanceUntilIdle()
            val actual = sut.state.value.scanner.notice

            assertEquals(expected, actual)
        }

    @Test
    fun `torch state follows the clicks when a torch is available`() =
        runTest(testDispatcher) {
            val expected = true to true
            sut.state.collectCurrentOnBackground()

            sut.onTorchAvailabilityChange(isAvailable = true)
            sut.onTorchClick()
            advanceUntilIdle()
            val scanner = sut.state.value.scanner
            val actual = scanner.isTorchAvailable to scanner.isTorchOn

            assertEquals(expected, actual)
        }
}
