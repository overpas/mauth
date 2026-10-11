package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

internal class OnCounterChangeHandlerTest {

    private val stateFlow = MutableStateFlow(State())
    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope = TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
        stateFlow = stateFlow,
        context = testDispatcher,
    )
    private val sut = OnCounterChangeHandler()

    @Test
    fun `Message CounterChanged is dispatched`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.CounterChanged(5L)

            sut.runWith(Intent.OnCounterChange(5L))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `Message CounterErrorChanged null dispatched when counter is valid`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.CounterErrorChanged(null)

            sut.runWith(Intent.OnCounterChange(5L))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `Message CounterChanged null is dispatched when field is emptied`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.CounterChanged(null)

            sut.runWith(Intent.OnCounterChange(null))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `Message CounterErrorChanged null dispatched when field is emptied`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.CounterErrorChanged(null)

            sut.runWith(Intent.OnCounterChange(null))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `Message CounterErrorChanged null dispatched when counter does not fit into Int`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.CounterErrorChanged(null)

            sut.runWith(Intent.OnCounterChange(2_147_483_648L))
            testDispatcher.scheduler.runCurrent()

            assertContains(dispatchedMessages, expected)
        }
}
