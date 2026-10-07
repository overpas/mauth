package by.overpas.mauth.feature.accounts.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.AccountsStore.Action
import by.overpas.mauth.feature.accounts.AccountsStore.Label
import by.overpas.mauth.feature.accounts.AccountsStore.Message
import by.overpas.mauth.feature.accounts.AccountsStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class HideToastHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow(State())
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = HideToastHandler()

    @Test
    fun `the toast is hidden after two seconds`() =
        runTest(testDispatcher) {
            with(testSafeCoroutineExecutorScope) {
                val expected = Message.ToastHidden(toastId = 7L)

                sut.runWith(Action.HideToast(toastId = 7L))
                testScheduler.advanceTimeBy(2_001L)
                testScheduler.runCurrent()

                assertContains(dispatchedMessages, expected)
            }
        }

    @Test
    fun `the toast stays before two seconds pass`() =
        runTest(testDispatcher) {
            with(testSafeCoroutineExecutorScope) {
                val expected = emptyList<Message>()

                sut.runWith(Action.HideToast(toastId = 7L))
                testScheduler.advanceTimeBy(1_999L)
                testScheduler.runCurrent()
                val actual = dispatchedMessages

                assertEquals(expected, actual)
            }
        }
}
