package by.overpas.mauth.feature.accounts.add.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.platform.CameraAccessStatus
import by.overpas.mauth.feature.accounts.FakeCameraAccess
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Intent
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Label
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Message
import by.overpas.mauth.feature.accounts.add.AccountAddStore.State
import by.overpas.mauth.feature.accounts.add.AddSheet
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
    fun `scanner opens at once when the access is on`() =
        with(testSafeCoroutineExecutorScope) {
            cameraAccess.currentStatus = CameraAccessStatus.Granted
            val expected = listOf(Label.OpenScanner)

            sut.runWith(Intent.OnScanClick)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `menu closes when the access is on`() =
        with(testSafeCoroutineExecutorScope) {
            cameraAccess.currentStatus = CameraAccessStatus.Granted
            val expected = listOf(Message.MenuClosed)

            sut.runWith(Intent.OnScanClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `rationale shows when the camera was never asked`() =
        with(testSafeCoroutineExecutorScope) {
            cameraAccess.currentStatus = CameraAccessStatus.NotAsked
            val expected = listOf(Message.MenuClosed, Message.SheetShown(AddSheet.CameraRationale))

            sut.runWith(Intent.OnScanClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `camera off sheet shows when the access is denied`() =
        with(testSafeCoroutineExecutorScope) {
            cameraAccess.currentStatus = CameraAccessStatus.Denied
            val expected = listOf(Message.MenuClosed, Message.SheetShown(AddSheet.CameraOff))

            sut.runWith(Intent.OnScanClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `scanner does not open when the camera was never asked`() =
        with(testSafeCoroutineExecutorScope) {
            cameraAccess.currentStatus = CameraAccessStatus.NotAsked
            val expected = emptyList<Label>()

            sut.runWith(Intent.OnScanClick)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `scanner does not open when the access is denied`() =
        with(testSafeCoroutineExecutorScope) {
            cameraAccess.currentStatus = CameraAccessStatus.Denied
            val expected = emptyList<Label>()

            sut.runWith(Intent.OnScanClick)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
