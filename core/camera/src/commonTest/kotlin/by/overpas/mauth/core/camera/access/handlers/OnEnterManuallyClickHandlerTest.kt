package by.overpas.mauth.core.camera.access.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.camera.access.CameraAccessStore.Intent
import by.overpas.mauth.core.camera.access.CameraAccessStore.Label
import by.overpas.mauth.core.camera.access.CameraAccessStore.Message
import by.overpas.mauth.core.camera.access.CameraAccessStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnEnterManuallyClickHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = MutableStateFlow(State()),
            context = StandardTestDispatcher(),
        )
    private val sut = OnEnterManuallyClickHandler()

    @Test
    fun `sheet closes`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.SheetClosed)

            sut.runWith(Intent.OnEnterManuallyClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `manual screen opens`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Label.NavigateToAddManually)

            sut.runWith(Intent.OnEnterManuallyClick)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }
}
