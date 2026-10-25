package by.overpas.mauth.core.camera.access.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.camera.access.CameraAccessSheet
import by.overpas.mauth.core.camera.access.CameraAccessStore.Intent
import by.overpas.mauth.core.camera.access.CameraAccessStore.Label
import by.overpas.mauth.core.camera.access.CameraAccessStore.Message
import by.overpas.mauth.core.camera.access.CameraAccessStore.State
import by.overpas.mauth.core.camera.access.FakeCameraAccess
import by.overpas.mauth.core.platform.CameraAccessStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnScanClickHandlerTest {

    private val cameraAccess = FakeCameraAccess(isSupported = true)
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = MutableStateFlow(State()),
            context = StandardTestDispatcher(),
        )
    private val sut = OnScanClickHandler(cameraAccess)

    @Test
    fun `access is granted with the key at once when the access is on`() =
        with(testSafeCoroutineExecutorScope) {
            cameraAccess.currentStatus = CameraAccessStatus.Granted
            val expected = listOf(Label.AccessGranted("scan"))

            sut.runWith(Intent.OnScanClick("scan"))
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `request key is kept`() =
        with(testSafeCoroutineExecutorScope) {
            cameraAccess.currentStatus = CameraAccessStatus.Granted
            val expected = listOf(Message.RequestKeyChanged("scan"))

            sut.runWith(Intent.OnScanClick("scan"))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `rationale shows when the camera was never asked`() =
        with(testSafeCoroutineExecutorScope) {
            cameraAccess.currentStatus = CameraAccessStatus.NotAsked
            val expected = listOf(
                Message.RequestKeyChanged("scan"),
                Message.SheetShown(CameraAccessSheet.Rationale),
            )

            sut.runWith(Intent.OnScanClick("scan"))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `camera off sheet shows when the access is denied`() =
        with(testSafeCoroutineExecutorScope) {
            cameraAccess.currentStatus = CameraAccessStatus.Denied
            val expected = listOf(
                Message.RequestKeyChanged("scan"),
                Message.SheetShown(CameraAccessSheet.Off),
            )

            sut.runWith(Intent.OnScanClick("scan"))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `access is not granted when the camera was never asked`() =
        with(testSafeCoroutineExecutorScope) {
            cameraAccess.currentStatus = CameraAccessStatus.NotAsked
            val expected = emptyList<Label>()

            sut.runWith(Intent.OnScanClick("scan"))
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `access is not granted when the access is denied`() =
        with(testSafeCoroutineExecutorScope) {
            cameraAccess.currentStatus = CameraAccessStatus.Denied
            val expected = emptyList<Label>()

            sut.runWith(Intent.OnScanClick("scan"))
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
