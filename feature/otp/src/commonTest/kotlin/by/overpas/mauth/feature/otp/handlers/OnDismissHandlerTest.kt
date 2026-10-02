package by.overpas.mauth.feature.otp.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.otp.DeleteOtpStore.Intent
import by.overpas.mauth.feature.otp.DeleteOtpStore.Message
import by.overpas.mauth.feature.otp.DeleteOtpStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

class OnDismissHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow<State>(State.Confirmation(otpId = "id"))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Nothing>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = OnDismissHandler()

    @Test
    fun `Message Closed dispatched on OnDismiss Intent`() =
        with(testSafeCoroutineExecutorScope) {
            sut.runWith(Intent.OnDismiss)

            assertContains(dispatchedMessages, Message.Closed)
        }
}
