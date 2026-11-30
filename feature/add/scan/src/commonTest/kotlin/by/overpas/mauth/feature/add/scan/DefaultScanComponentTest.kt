package by.overpas.mauth.feature.add.scan

import by.overpas.mauth.core.account.result.AccountResult
import by.overpas.mauth.core.platform.CameraAccessStatus
import by.overpas.mauth.core.test.collectCurrentOnBackground
import by.overpas.mauth.feature.add.scan.di.ScanGraph
import com.arkivanov.decompose.DefaultComponentContext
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

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultScanComponentTest {

    private val testDispatcher = StandardTestDispatcher()
    private val lifecycle = LifecycleRegistry()
    private val otpDb = FakeOtpDb()
    private val cameraAccess = FakeCameraAccess()
    private val navigator = FakeScanNavigator()
    private val accountResults = FakeAccountResults()
    private val graph = createGraphFactory<ScanGraph.Factory>()
        .create(
            dependencies = FakeScanAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
                otpDb = otpDb,
                cameraAccess = cameraAccess,
            ),
            rootDependencies = FakeScanRootDependencies(
                scanNavigator = navigator,
                accountResults = accountResults,
            ),
        )

    private val sut: ScanComponent by lazy {
        graph.componentFactory.create(
            componentContext = DefaultComponentContext(lifecycle = lifecycle),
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
    fun `initial state has no notice and no torch`() {
        val expected = ScanState()

        val actual = sut.state.value

        assertEquals(expected, actual)
    }

    @Test
    fun `account code is saved and posted as an account result`() =
        runTest(testDispatcher) {
            val expected = listOf<AccountResult>(AccountResult.Added("test_id"))
            sut.state.collectCurrentOnBackground()

            sut.onCodeRead("otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP")
            advanceUntilIdle()
            val actual = accountResults.posted

            assertEquals(expected, actual)
        }

    @Test
    fun `account code is saved and closes the scanner`() =
        runTest(testDispatcher) {
            val expected = 1
            sut.state.collectCurrentOnBackground()

            sut.onCodeRead("otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP")
            advanceUntilIdle()
            val actual = navigator.closedCount

            assertEquals(expected, actual)
        }

    @Test
    fun `other text shows the not an account notice in the state`() =
        runTest(testDispatcher) {
            val expected = ScanState(notice = ScanNotice.NotAnAccount)
            sut.state.collectCurrentOnBackground()

            sut.onCodeRead("hello")
            advanceUntilIdle()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `camera error shows its notice in the state`() =
        runTest(testDispatcher) {
            val expected = ScanState(notice = ScanNotice.CameraError)
            sut.state.collectCurrentOnBackground()

            sut.onCameraError()
            advanceUntilIdle()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `torch state follows the clicks when a torch is available`() =
        runTest(testDispatcher) {
            val expected = ScanState(isTorchOn = true, isTorchAvailable = true)
            sut.state.collectCurrentOnBackground()

            sut.onTorchAvailabilityChange(isAvailable = true)
            sut.onTorchClick()
            advanceUntilIdle()
            val actual = sut.state.value

            assertEquals(expected, actual)
        }

    @Test
    fun `enter manually is reported to the navigator`() =
        runTest(testDispatcher) {
            val expected = 1
            sut.state.collectCurrentOnBackground()

            sut.onEnterManuallyClick()
            advanceUntilIdle()
            val actual = navigator.navigatedToAddManuallyCount

            assertEquals(expected, actual)
        }

    @Test
    fun `close is reported to the navigator`() =
        runTest(testDispatcher) {
            val expected = 1
            sut.state.collectCurrentOnBackground()

            sut.onCloseClick()
            advanceUntilIdle()
            val actual = navigator.closedCount

            assertEquals(expected, actual)
        }

    @Test
    fun `resume with the access on keeps the scanner open`() =
        runTest(testDispatcher) {
            val expected = 0

            sut.state.collectCurrentOnBackground()
            lifecycle.resume()
            advanceUntilIdle()
            val actual = navigator.closedCount

            assertEquals(expected, actual)
        }

    @Test
    fun `resume after the access was lost closes the scanner`() =
        runTest(testDispatcher) {
            val expected = 1
            cameraAccess.currentStatus = CameraAccessStatus.Denied

            sut.state.collectCurrentOnBackground()
            lifecycle.resume()
            advanceUntilIdle()
            val actual = navigator.closedCount

            assertEquals(expected, actual)
        }
}
