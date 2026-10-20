package by.overpas.mauth.feature.accounts.add.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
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

class OnCameraAccessResultHandlerTest {

    private val cameraAccess = FakeCameraAccess(isSupported = true)
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = MutableStateFlow(State()),
            context = StandardTestDispatcher(),
        )
    private val sut = OnCameraAccessResultHandler()

    @Test
    fun `scanner opens when the access is granted`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Label.OpenScanner)

            sut.runWith(Intent.OnCameraAccessResult(isGranted = true))
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `camera off sheet does not show when the access is granted`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.CameraAccessAnswered)

            sut.runWith(Intent.OnCameraAccessResult(isGranted = true))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `camera off sheet shows when the access is denied`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.CameraAccessAnswered, Message.SheetShown(AddSheet.CameraOff))

            sut.runWith(Intent.OnCameraAccessResult(isGranted = false))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `scanner does not open when the access is denied`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = emptyList<Label>()

            sut.runWith(Intent.OnCameraAccessResult(isGranted = false))
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
