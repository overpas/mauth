package by.overpas.mauth.feature.otp.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.otp.DeleteOtpStore.Intent
import by.overpas.mauth.feature.otp.DeleteOtpStore.Message
import by.overpas.mauth.feature.otp.DeleteOtpStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class OnDeleteClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow<State>(State.Menu(otpId = "id"))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Nothing>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = OnDeleteClickHandler()

    @Test
    fun `Message ConfirmationOpened dispatched with the otp id of the menu`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.ConfirmationOpened(otpId = "id")

            sut.runWith(Intent.OnDeleteClick)

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `no Message dispatched when no menu is open`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State.Idle
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnDeleteClick)

            assertEquals(expected, dispatchedMessages)
        }
}
