package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.platform.CameraAccessStatus
import by.overpas.mauth.core.test.collectCurrentOnBackground
import by.overpas.mauth.feature.accounts.di.AccountsGraph
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.backhandler.BackDispatcher
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Duration.Companion.seconds

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultAccountsComponentEntryTest {

    private val testDispatcher = StandardTestDispatcher()
    private val backDispatcher = BackDispatcher()
    private val cameraAccess = FakeCameraAccess(CameraAccessStatus.Granted, isSupported = true)
    private val navigator = FakeAccountsNavigator()
    private val graph = createGraphFactory<AccountsGraph.Factory>()
        .create(
            dependencies = FakeAccountsAppDependencies(
                cameraAccess = cameraAccess,
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            ),
            rootDependencies = FakeAccountsRootDependencies(navigator = navigator),
        )

    private val sut: AccountsComponent by lazy {
        graph.componentFactory.create(
            DefaultComponentContext(
                lifecycle = LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                backHandler = backDispatcher,
            ),
        )
    }

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `scanner is closed at first`() =
        runTest(testDispatcher) {
            val actual = sut.entry.scanSlot.value.child

            assertNull(actual)
        }

    @Test
    fun `scanner opens after a click on scan while the access is on`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.entry.onAddClick()
            sut.entry.onScanClick()
            advanceUntilIdle()
            val actual = sut.entry.scanSlot.value.child

            assertNotNull(actual)
        }

    @Test
    fun `scanner opens after the access is granted in the prompt`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.entry.onCameraAccessResult(isGranted = true)
            advanceUntilIdle()
            val actual = sut.entry.scanSlot.value.child

            assertNotNull(actual)
        }

    @Test
    fun `scanner stays closed after the access is denied in the prompt`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.entry.onCameraAccessResult(isGranted = false)
            advanceUntilIdle()
            val actual = sut.entry.scanSlot.value.child

            assertNull(actual)
        }

    @Test
    fun `camera access request is emitted after a click on use the camera`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()

            sut.entry.onUseCameraClick()
            runCurrent()
            val actual = sut.entry.cameraAccessRequests.first()

            assertEquals(Unit, actual)
        }

    @Test
    fun `back closes the open menu`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()
            sut.entry.state.collectCurrentOnBackground()

            sut.entry.onAddClick()
            advanceUntilIdle()
            backDispatcher.back()
            advanceUntilIdle()
            val isMenuOpen = sut.entry.state.value.isMenuOpen

            assertFalse(isMenuOpen)
        }

    @Test
    fun `added account closes the scanner`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()
            sut.entry.onScanClick()
            advanceUntilIdle()

            checkNotNull(sut.entry.scanSlot.value.child).instance
                .onCodeRead("otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP")
            advanceUntilIdle()
            val actual = sut.entry.scanSlot.value.child

            assertNull(actual)
        }

    @Test
    fun `added account is announced`() =
        runTest(testDispatcher) {
            val expected = AccountsNotification.AccountAdded("test_id")
            sut.state.collectCurrentOnBackground()
            sut.entry.onScanClick()
            advanceUntilIdle()

            checkNotNull(sut.entry.scanSlot.value.child).instance
                .onCodeRead("otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP")
            runCurrent()
            val actual = sut.state.value.notification

            assertEquals(expected, actual)
        }

    @Test
    fun `added account is marked`() =
        runTest(testDispatcher) {
            val expected = "test_id"
            sut.state.collectCurrentOnBackground()
            sut.entry.onScanClick()
            advanceUntilIdle()

            checkNotNull(sut.entry.scanSlot.value.child).instance
                .onCodeRead("otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP")
            runCurrent()
            val actual = sut.state.value.markedAccountId

            assertEquals(expected, actual)
        }

    @Test
    fun `mark goes away with the announcement`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()
            sut.entry.onScanClick()
            advanceUntilIdle()

            checkNotNull(sut.entry.scanSlot.value.child).instance
                .onCodeRead("otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP")
            runCurrent()
            advanceTimeBy(3.seconds)
            runCurrent()
            val actual = sut.state.value.markedAccountId

            assertNull(actual)
        }

    @Test
    fun `enter manually in the scanner closes it and opens the add screen`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()
            sut.entry.onScanClick()
            advanceUntilIdle()

            checkNotNull(sut.entry.scanSlot.value.child).instance.onEnterManuallyClick()
            advanceUntilIdle()
            val actual = sut.entry.scanSlot.value.child

            assertNull(actual)
        }

    @Test
    fun `enter manually in the scanner navigates to the add screen`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()
            sut.entry.onScanClick()
            advanceUntilIdle()

            checkNotNull(sut.entry.scanSlot.value.child).instance.onEnterManuallyClick()
            advanceUntilIdle()
            val isNavigated = navigator.isNavigateToAddManuallyCalled

            assertTrue(isNavigated)
        }

    @Test
    fun `close in the scanner closes it`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()
            sut.entry.onScanClick()
            advanceUntilIdle()

            checkNotNull(sut.entry.scanSlot.value.child).instance.onCloseClick()
            advanceUntilIdle()
            val actual = sut.entry.scanSlot.value.child

            assertNull(actual)
        }

    @Test
    fun `close in the scanner navigates nowhere`() =
        runTest(testDispatcher) {
            sut.state.collectCurrentOnBackground()
            sut.entry.onScanClick()
            advanceUntilIdle()

            checkNotNull(sut.entry.scanSlot.value.child).instance.onCloseClick()
            advanceUntilIdle()
            val isNavigated = navigator.isNavigateToAddManuallyCalled

            assertFalse(isNavigated)
        }
}
