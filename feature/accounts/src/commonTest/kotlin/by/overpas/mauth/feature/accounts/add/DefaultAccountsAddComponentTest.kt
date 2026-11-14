package by.overpas.mauth.feature.accounts.add

import by.overpas.mauth.core.platform.CameraAccessStatus
import by.overpas.mauth.core.qrimage.QrImageReadResult
import by.overpas.mauth.core.test.collectCurrentOnBackground
import by.overpas.mauth.feature.accounts.AccountsScreenFactory
import by.overpas.mauth.feature.accounts.FakeAccountsAppDependencies
import by.overpas.mauth.feature.accounts.FakeAccountsNavigator
import by.overpas.mauth.feature.accounts.FakeAccountsRootDependencies
import by.overpas.mauth.feature.accounts.FakeCameraAccess
import by.overpas.mauth.feature.accounts.FakePickedImage
import by.overpas.mauth.feature.accounts.di.AccountsGraph
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.backhandler.BackDispatcher
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
import dev.zacsweers.metro.createGraphFactory
import kotlinx.coroutines.CompletableDeferred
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
internal class DefaultAccountsAddComponentTest {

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
    fun setUpMainDispatcher() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDownMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onNewAccountClick invokes navigator`() =
        runTest(testDispatcher) {
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(LifecycleRegistry(initialState = Lifecycle.State.CREATED)),
            )
            runCurrent()

            sut.add.onNewAccountClick()
            sut.add.onEnterManuallyClick()
            advanceUntilIdle()

            assertTrue(fakeAccountsNavigator.isNavigateToAddManuallyCalled)
        }

    @Test
    fun `scan click while the access is on navigates to the scanner`() =
        runTest(testDispatcher) {
            val navigator = FakeAccountsNavigator()
            val graph = createGraphFactory<AccountsGraph.Factory>()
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
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            sut.add.state.collectCurrentOnBackground()

            sut.add.onNewAccountClick()
            sut.add.onScanClick()
            advanceUntilIdle()
            val isNavigated = navigator.isNavigateToScanCalled

            assertTrue(isNavigated)
        }

    @Test
    fun `import click navigates to the import screen`() =
        runTest(testDispatcher) {
            val navigator = FakeAccountsNavigator()
            val graph = createGraphFactory<AccountsGraph.Factory>()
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
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            sut.add.state.collectCurrentOnBackground()

            sut.add.onNewAccountClick()
            sut.add.onImportClick()
            advanceUntilIdle()
            val isNavigated = navigator.isNavigateToImportCalled

            assertTrue(isNavigated)
        }

    @Test
    fun `access granted in the prompt navigates to the scanner`() =
        runTest(testDispatcher) {
            val navigator = FakeAccountsNavigator()
            val graph = createGraphFactory<AccountsGraph.Factory>()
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
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            sut.add.state.collectCurrentOnBackground()

            sut.add.onNewAccountClick()
            sut.add.onScanClick()
            advanceUntilIdle()
            sut.cameraAccess.onUseCameraClick()
            advanceUntilIdle()
            sut.cameraAccess.onResult(isGranted = true)
            advanceUntilIdle()
            val isNavigated = navigator.isNavigateToScanCalled

            assertTrue(isNavigated)
        }

    @Test
    fun `access denied in the prompt does not navigate to the scanner`() =
        runTest(testDispatcher) {
            val navigator = FakeAccountsNavigator()
            val graph = createGraphFactory<AccountsGraph.Factory>()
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
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )

            sut.cameraAccess.onResult(isGranted = false)
            advanceUntilIdle()
            val isNavigated = navigator.isNavigateToScanCalled

            assertFalse(isNavigated)
        }

    @Test
    fun `back closes the open menu`() =
        runTest(testDispatcher) {
            val backDispatcher = BackDispatcher()
            val graph = createGraphFactory<AccountsGraph.Factory>()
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
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    lifecycle = LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                    backHandler = backDispatcher,
                ),
            )
            sut.add.state.collectCurrentOnBackground()

            sut.add.onNewAccountClick()
            advanceUntilIdle()
            backDispatcher.back()
            advanceUntilIdle()
            val isAddMenuOpen = sut.add.state.value.isMenuOpen

            assertFalse(isAddMenuOpen)
        }

    @Test
    fun `add menu stays closed while an image is read`() =
        runTest(testDispatcher) {
            val dependencies = FakeAccountsAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            )
            dependencies.qrImageReader.gate = CompletableDeferred()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            sut.add.state.collectCurrentOnBackground()
            sut.image.onPicked(FakePickedImage())
            runCurrent()

            sut.add.onNewAccountClick()
            runCurrent()
            val isMenuOpen = sut.add.state.value.isMenuOpen

            assertFalse(isMenuOpen)
        }

    @Test
    fun `add menu stays closed while an image is being read`() =
        runTest(testDispatcher) {
            val dependencies = FakeAccountsAppDependencies(
                mainDispatcher = testDispatcher,
                computationDispatcher = testDispatcher,
            )
            dependencies.qrImageReader.result = QrImageReadResult.NoCode
            dependencies.qrImageReader.gate = CompletableDeferred()
            val graph = createGraphFactory<AccountsGraph.Factory>()
                .create(
                    dependencies = dependencies,
                    rootDependencies = FakeAccountsRootDependencies(),
                )
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            sut.add.state.collectCurrentOnBackground()

            sut.image.onPicked(FakePickedImage())
            runCurrent()
            sut.add.onNewAccountClick()
            runCurrent()
            val isOpen = sut.add.state.value.isMenuOpen

            assertFalse(isOpen)
        }

    @Test
    fun `import is available where the camera is supported`() =
        runTest(testDispatcher) {
            val graph = createGraphFactory<AccountsGraph.Factory>()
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
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            sut.add.state.collectCurrentOnBackground()

            val isCameraAvailable = sut.add.state.value.isCameraAvailable

            assertTrue(isCameraAvailable)
        }

    @Test
    fun `add click opens the menu`() =
        runTest(testDispatcher) {
            val sut = AccountsScreenFactory(graph).create(
                DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
            )
            sut.add.state.collectCurrentOnBackground()

            sut.add.onNewAccountClick()
            advanceUntilIdle()
            val isMenuOpen = sut.add.state.value.isMenuOpen

            assertTrue(isMenuOpen)
        }
}
