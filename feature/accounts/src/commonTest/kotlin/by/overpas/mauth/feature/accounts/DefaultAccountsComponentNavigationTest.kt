package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.platform.CameraAccessStatus
import by.overpas.mauth.core.test.collectCurrentOnBackground
import by.overpas.mauth.feature.accounts.di.AccountsGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.backhandler.BackDispatcher
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
class DefaultAccountsComponentNavigationTest {

    private val testDispatcher = StandardTestDispatcher()
    private val fakeAccountsNavigator = FakeAccountsNavigator()
    private val graph = createGraphFactory<AccountsGraph.Factory>()
        .create(
            dependencies = FakeAccountsAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            ),
            rootDependencies = FakeAccountsRootDependencies(
                navigator = fakeAccountsNavigator,
            ),
        )

    @BeforeTest
    fun setup() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun teardown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onNewAccountClick invokes navigator`() =
        runTest(testDispatcher) {
            val sut = graph.componentFactory.create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )
            runCurrent()

            sut.onNewAccountClick()
            advanceUntilIdle()

            assertTrue(fakeAccountsNavigator.isNavigateToAddManuallyCalled)
        }

    @Test
    fun `scanner is closed at first`() =
        runTest(testDispatcher) {
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(CameraAccessStatus.Granted, isSupported = true),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)))

            val actual = sut.scanSlot.value.child

            assertNull(actual)
        }

    @Test
    fun `scanner opens after a click on scan while the access is on`() =
        runTest(testDispatcher) {
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(CameraAccessStatus.Granted, isSupported = true),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)))
            sut.state.collectCurrentOnBackground()

            sut.onNewAccountClick()
            sut.onScanClick()
            advanceUntilIdle()
            val actual = sut.scanSlot.value.child

            assertNotNull(actual)
        }

    @Test
    fun `scanner opens after the access is granted in the prompt`() =
        runTest(testDispatcher) {
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(CameraAccessStatus.Granted, isSupported = true),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)))
            sut.state.collectCurrentOnBackground()

            sut.onCameraAccessResult(isGranted = true)
            advanceUntilIdle()
            val actual = sut.scanSlot.value.child

            assertNotNull(actual)
        }

    @Test
    fun `scanner stays closed after the access is denied in the prompt`() =
        runTest(testDispatcher) {
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(CameraAccessStatus.Granted, isSupported = true),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)))
            sut.state.collectCurrentOnBackground()

            sut.onCameraAccessResult(isGranted = false)
            advanceUntilIdle()
            val actual = sut.scanSlot.value.child

            assertNull(actual)
        }

    @Test
    fun `back closes the open menu`() =
        runTest(testDispatcher) {
            val backDispatcher = BackDispatcher()
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(CameraAccessStatus.Granted, isSupported = true),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        lifecycle = LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                        backHandler = backDispatcher,
                    ),
                )
            sut.state.collectCurrentOnBackground()

            sut.onNewAccountClick()
            advanceUntilIdle()
            backDispatcher.back()
            advanceUntilIdle()
            val isAddMenuOpen = sut.state.value.isAddMenuOpen

            assertFalse(isAddMenuOpen)
        }

    @Test
    fun `added account closes the scanner`() =
        runTest(testDispatcher) {
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(CameraAccessStatus.Granted, isSupported = true),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)))
            sut.state.collectCurrentOnBackground()
            sut.onScanClick()
            advanceUntilIdle()

            checkNotNull(sut.scanSlot.value.child).instance
                .onCodeRead("otpauth://totp/GitHub:octocat?secret=JBSWY3DPEHPK3PXP")
            advanceUntilIdle()
            val actual = sut.scanSlot.value.child

            assertNull(actual)
        }

    @Test
    fun `enter manually in the scanner closes it and opens the add screen`() =
        runTest(testDispatcher) {
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(CameraAccessStatus.Granted, isSupported = true),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)))
            sut.state.collectCurrentOnBackground()
            sut.onScanClick()
            advanceUntilIdle()

            checkNotNull(sut.scanSlot.value.child).instance.onEnterManuallyClick()
            advanceUntilIdle()
            val actual = sut.scanSlot.value.child

            assertNull(actual)
        }

    @Test
    fun `enter manually in the scanner navigates to the add screen`() =
        runTest(testDispatcher) {
            val navigator = FakeAccountsNavigator()
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(CameraAccessStatus.Granted, isSupported = true),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(navigator = navigator),
                )
                .componentFactory
                .create(DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)))
            sut.state.collectCurrentOnBackground()
            sut.onScanClick()
            advanceUntilIdle()

            checkNotNull(sut.scanSlot.value.child).instance.onEnterManuallyClick()
            advanceUntilIdle()
            val isNavigated = navigator.isNavigateToAddManuallyCalled

            assertTrue(isNavigated)
        }

    @Test
    fun `close in the scanner closes it`() =
        runTest(testDispatcher) {
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(CameraAccessStatus.Granted, isSupported = true),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(),
                )
                .componentFactory
                .create(DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)))
            sut.state.collectCurrentOnBackground()
            sut.onScanClick()
            advanceUntilIdle()

            checkNotNull(sut.scanSlot.value.child).instance.onCloseClick()
            advanceUntilIdle()
            val actual = sut.scanSlot.value.child

            assertNull(actual)
        }

    @Test
    fun `close in the scanner navigates nowhere`() =
        runTest(testDispatcher) {
            val navigator = FakeAccountsNavigator()
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(CameraAccessStatus.Granted, isSupported = true),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(navigator = navigator),
                )
                .componentFactory
                .create(DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)))
            sut.state.collectCurrentOnBackground()
            sut.onScanClick()
            advanceUntilIdle()

            checkNotNull(sut.scanSlot.value.child).instance.onCloseClick()
            advanceUntilIdle()
            val isNavigated = navigator.isNavigateToAddManuallyCalled

            assertFalse(isNavigated)
        }
}
