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

class OnEnterManuallyClickHandlerTest {

    private val cameraAccess = FakeCameraAccess(isSupported = true)
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = MutableStateFlow(State()),
            context = StandardTestDispatcher(),
        )
    private val sut = OnEnterManuallyClickHandler()

    @Test
    fun `menu and sheet close`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = listOf(Message.MenuClosed, Message.SheetClosed)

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
