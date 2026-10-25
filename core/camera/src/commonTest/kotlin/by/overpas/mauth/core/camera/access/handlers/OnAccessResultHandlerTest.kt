package by.overpas.mauth.core.camera.access.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.camera.access.CameraAccessSheet
import by.overpas.mauth.core.camera.access.CameraAccessStore.Intent
import by.overpas.mauth.core.camera.access.CameraAccessStore.Label
import by.overpas.mauth.core.camera.access.CameraAccessStore.Message
import by.overpas.mauth.core.camera.access.CameraAccessStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnAccessResultHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = MutableStateFlow(State(isAccessRequested = true, requestKey = "scan")),
            context = StandardTestDispatcher(),
        )
    private val sut = OnAccessResultHandler()

    @Test
    fun `access is granted with the kept key when the access is granted`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Label.AccessGranted("scan"))

            sut.runWith(Intent.OnAccessResult(isGranted = true))
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `camera off sheet does not show when the access is granted`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.AccessAnswered)

            sut.runWith(Intent.OnAccessResult(isGranted = true))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `camera off sheet shows when the access is denied`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.AccessAnswered, Message.SheetShown(CameraAccessSheet.Off))

            sut.runWith(Intent.OnAccessResult(isGranted = false))
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `access is not granted when the access is denied`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = emptyList<Label>()

            sut.runWith(Intent.OnAccessResult(isGranted = false))
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
