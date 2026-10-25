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

class OnStepDismissHandlerTest {

    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = MutableStateFlow(State()),
            context = StandardTestDispatcher(),
        )
    private val sut = OnStepDismissHandler()

    @Test
    fun `step closes`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.StepClosed)

            sut.runWith(Intent.OnStepDismiss)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
