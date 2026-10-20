package by.overpas.mauth.feature.accounts.add.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.FakeCameraAccess
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Intent
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Label
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Message
import by.overpas.mauth.feature.accounts.add.AccountAddStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class OnUseCameraClickHandlerTest {

    private val cameraAccess = FakeCameraAccess(isSupported = true)
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = MutableStateFlow(State()),
            context = StandardTestDispatcher(),
        )
    private val sut = OnUseCameraClickHandler(cameraAccess)

    @Test
    fun `sheet closes and camera access is requested`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.SheetClosed, Message.CameraAccessRequested)

            sut.runWith(Intent.OnUseCameraClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }

    @Test
    fun `no label is published`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = emptyList<Label>()

            sut.runWith(Intent.OnUseCameraClick)
            val actual = publishedLabels

            assertEquals(expected, actual)
        }

    @Test
    fun `camera is marked as asked`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = 1

            sut.runWith(Intent.OnUseCameraClick)
            val actual = cameraAccess.askedCount

            assertEquals(expected, actual)
        }
}
