package by.overpas.mauth.feature.add.scan.scan.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.platform.CameraAccessStatus
import by.overpas.mauth.feature.add.scan.FakeCameraAccess
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Action
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Intent
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Label
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Message
import by.overpas.mauth.feature.add.scan.scan.ScanStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnResumeHandlerTest {

    private val cameraAccess = FakeCameraAccess()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State()),
            context = StandardTestDispatcher(),
        )
    private val sut = OnResumeHandler(cameraAccess)

    @Test
    fun `scanner stays open while the access is on`() =
        with(testSafeCoroutineExecutorScope) {
            cameraAccess.currentStatus = CameraAccessStatus.Granted
            val expected = emptyList<Label>()

            sut.runWith(Intent.OnResume)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `scanner closes when the access is denied`() =
        with(testSafeCoroutineExecutorScope) {
            cameraAccess.currentStatus = CameraAccessStatus.Denied
            val expected = listOf(Label.Close)

            sut.runWith(Intent.OnResume)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `scanner closes when the access was never asked`() =
        with(testSafeCoroutineExecutorScope) {
            cameraAccess.currentStatus = CameraAccessStatus.NotAsked
            val expected = listOf(Label.Close)

            sut.runWith(Intent.OnResume)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
