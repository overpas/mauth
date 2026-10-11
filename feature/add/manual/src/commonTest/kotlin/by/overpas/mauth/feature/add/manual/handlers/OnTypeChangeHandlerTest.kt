package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.core.otp.OtpType
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

internal class OnTypeChangeHandlerTest {

    private val stateFlow = MutableStateFlow(State())
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
        stateFlow = stateFlow,
        context = testDispatcher,
    )
    private val sut = OnTypeChangeHandler()

    @Test
    fun `Message TypeChanged is dispatched`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.TypeChanged(OtpType.HOTP)

            sut.runWith(Intent.OnTypeChange(OtpType.HOTP))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `Message CounterErrorChanged null is dispatched when type changes`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.CounterErrorChanged(null)

            sut.runWith(Intent.OnTypeChange(OtpType.TOTP))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }
}
