package by.overpas.mauth.core.camera.access.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.camera.access.CameraAccessStore.Intent
import by.overpas.mauth.core.camera.access.CameraAccessStore.Label
import by.overpas.mauth.core.camera.access.CameraAccessStore.Message
import by.overpas.mauth.core.camera.access.CameraAccessStore.State
import by.overpas.mauth.core.camera.access.FakeCameraAccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnOpenSettingsClickHandlerTest {

    private val cameraAccess = FakeCameraAccess(isSupported = true)
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = MutableStateFlow(State()),
            context = StandardTestDispatcher(),
        )
    private val sut = OnOpenSettingsClickHandler(cameraAccess)

    @Test
    fun `sheet closes`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.SheetClosed)

            sut.runWith(Intent.OnOpenSettingsClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `settings open`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = 1

            sut.runWith(Intent.OnOpenSettingsClick)
            val actual = cameraAccess.openedSettingsCount

            assertEquals(expected, actual)
        }
}
