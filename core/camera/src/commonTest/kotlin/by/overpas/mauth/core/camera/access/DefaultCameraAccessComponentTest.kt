package by.overpas.mauth.core.camera.access

import by.overpas.mauth.core.platform.CameraAccessStatus
import by.overpas.mauth.core.test.collectCurrentOnBackground
import com.arkivanov.decompose.DefaultComponentContext
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.LifecycleRegistry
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
import kotlin.test.assertNull
import kotlin.test.assertTrue

@OptIn(ExperimentalCoroutinesApi::class)
internal class DefaultCameraAccessComponentTest {

    private val testDispatcher = StandardTestDispatcher()

    @BeforeTest
    fun setUpMainDispatcher() {
        Dispatchers.setMain(testDispatcher)
    }

    @AfterTest
    fun tearDownMainDispatcher() {
        Dispatchers.resetMain()
    }

    @Test
    fun `use camera click requests the access`() =
        runTest(testDispatcher) {
            val graph = createGraphFactory<TestCameraAccessGraph.Factory>()
                .create(
                    FakeCameraAccessDependencies(
                        cameraAccess = FakeCameraAccess(CameraAccessStatus.NotAsked),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                )
            val sut = graph.componentFactory.create(
                componentContext = DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
                store = graph.storeFactory.create(autoInit = true),
            )
            sut.state.collectCurrentOnBackground()

            sut.onUseCameraClick()
            advanceUntilIdle()
            val isAccessRequested = sut.state.value.isAccessRequested

            assertTrue(isAccessRequested)
        }

    @Test
    fun `denied result shows the camera off step`() =
        runTest(testDispatcher) {
            val graph = createGraphFactory<TestCameraAccessGraph.Factory>()
                .create(
                    FakeCameraAccessDependencies(
                        cameraAccess = FakeCameraAccess(CameraAccessStatus.NotAsked),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                )
            val sut = graph.componentFactory.create(
                componentContext = DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
                store = graph.storeFactory.create(autoInit = true),
            )
            sut.state.collectCurrentOnBackground()

            sut.onResult(isGranted = false)
            advanceUntilIdle()
            val actual = sut.state.value.step

            assertEquals(CameraAccessStep.Off, actual)
        }

    @Test
    fun `step dismiss closes the rationale`() =
        runTest(testDispatcher) {
            val graph = createGraphFactory<TestCameraAccessGraph.Factory>()
                .create(
                    FakeCameraAccessDependencies(
                        cameraAccess = FakeCameraAccess(CameraAccessStatus.NotAsked),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                )
            val store = graph.storeFactory.create(autoInit = true)
            val sut = graph.componentFactory.create(
                componentContext = DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
                store = store,
            )
            sut.state.collectCurrentOnBackground()
            store.accept(CameraAccessStore.Intent.OnScanClick("scan"))
            advanceUntilIdle()

            sut.onStepDismiss()
            advanceUntilIdle()
            val actual = sut.state.value.step

            assertNull(actual)
        }

    @Test
    fun `open settings click opens the settings`() =
        runTest(testDispatcher) {
            val cameraAccess = FakeCameraAccess(CameraAccessStatus.Denied)
            val graph = createGraphFactory<TestCameraAccessGraph.Factory>()
                .create(
                    FakeCameraAccessDependencies(
                        cameraAccess = cameraAccess,
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                )
            val sut = graph.componentFactory.create(
                componentContext = DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
                store = graph.storeFactory.create(autoInit = true),
            )

            sut.onOpenSettingsClick()
            advanceUntilIdle()
            val actual = cameraAccess.openedSettingsCount

            assertEquals(1, actual)
        }

    @Test
    fun `enter manually click closes the camera off step`() =
        runTest(testDispatcher) {
            val graph = createGraphFactory<TestCameraAccessGraph.Factory>()
                .create(
                    FakeCameraAccessDependencies(
                        cameraAccess = FakeCameraAccess(CameraAccessStatus.Denied),
                        mainDispatcher = testDispatcher,
                        computationDispatcher = testDispatcher,
                    ),
                )
            val store = graph.storeFactory.create(autoInit = true)
            val sut = graph.componentFactory.create(
                componentContext = DefaultComponentContext(
                    LifecycleRegistry(initialState = Lifecycle.State.CREATED),
                ),
                store = store,
            )
            sut.state.collectCurrentOnBackground()
            store.accept(CameraAccessStore.Intent.OnScanClick("scan"))
            advanceUntilIdle()

            sut.onEnterManuallyClick()
            advanceUntilIdle()
            val actual = sut.state.value.step

            assertNull(actual)
        }
}
