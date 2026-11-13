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
            sut.onEnterManuallyClick()
            advanceUntilIdle()

            assertTrue(fakeAccountsNavigator.isNavigateToAddManuallyCalled)
        }

    @Test
    fun `scan click while the access is on navigates to the scanner`() =
        runTest(testDispatcher) {
            val navigator = FakeAccountsNavigator()
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Granted,
                            isSupported = true,
                        ),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(navigator = navigator),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            sut.state.collectCurrentOnBackground()

            sut.onNewAccountClick()
            sut.onScanClick()
            advanceUntilIdle()
            val isNavigated = navigator.isNavigateToScanCalled

            assertTrue(isNavigated)
        }

    @Test
    fun `import click navigates to the import screen`() =
        runTest(testDispatcher) {
            val navigator = FakeAccountsNavigator()
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Granted,
                            isSupported = true,
                        ),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(navigator = navigator),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            sut.state.collectCurrentOnBackground()

            sut.onNewAccountClick()
            sut.onImportClick()
            advanceUntilIdle()
            val isNavigated = navigator.isNavigateToImportCalled

            assertTrue(isNavigated)
        }

    @Test
    fun `access granted in the prompt navigates to the scanner`() =
        runTest(testDispatcher) {
            val navigator = FakeAccountsNavigator()
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.NotAsked,
                            isSupported = true,
                        ),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(navigator = navigator),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            sut.state.collectCurrentOnBackground()

            sut.onNewAccountClick()
            sut.onScanClick()
            advanceUntilIdle()
            sut.onUseCameraClick()
            advanceUntilIdle()
            sut.onCameraAccessResult(isGranted = true)
            advanceUntilIdle()
            val isNavigated = navigator.isNavigateToScanCalled

            assertTrue(isNavigated)
        }

    @Test
    fun `access denied in the prompt does not navigate to the scanner`() =
        runTest(testDispatcher) {
            val navigator = FakeAccountsNavigator()
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Granted,
                            isSupported = true,
                        ),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                    rootDependencies = FakeAccountsRootDependencies(navigator = navigator),
                )
                .componentFactory
                .create(
                    DefaultComponentContext(
                        LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    ),
                )
            sut.state.collectCurrentOnBackground()

            sut.onCameraAccessResult(isGranted = false)
            advanceUntilIdle()
            val isNavigated = navigator.isNavigateToScanCalled

            assertFalse(isNavigated)
        }

    @Test
    fun `back closes the open menu`() =
        runTest(testDispatcher) {
            val backDispatcher = BackDispatcher()
            val sut = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = FakeAccountsAppDependencies(
                        cameraAccess = FakeCameraAccess(
                            CameraAccessStatus.Granted,
                            isSupported = true,
                        ),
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
}
