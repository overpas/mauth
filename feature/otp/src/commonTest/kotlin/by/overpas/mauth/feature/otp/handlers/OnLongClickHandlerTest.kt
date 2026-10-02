package by.overpas.mauth.feature.otp.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.otp.DeleteOtpStore.Intent
import by.overpas.mauth.feature.otp.DeleteOtpStore.Message
import by.overpas.mauth.feature.otp.DeleteOtpStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

class OnLongClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow<State>(State.Idle)
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Nothing>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = OnLongClickHandler()

    @Test
    fun `Message MenuOpened dispatched with the long clicked otp id`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.MenuOpened(otpId = "id")

            sut.runWith(Intent.OnLongClick(otpId = "id"))

            assertContains(dispatchedMessages, expected)
        }
}
