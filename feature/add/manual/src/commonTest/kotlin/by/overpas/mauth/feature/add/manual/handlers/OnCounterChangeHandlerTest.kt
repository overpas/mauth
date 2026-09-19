package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.CounterError
import by.overpas.mauth.feature.add.manual.CounterValidator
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
    private val counterValidator = CounterValidator()
    private val handler = OnCounterChangeHandler(
        counterValidator = counterValidator,
    )

    @Test
    fun `Message CounterChanged is dispatched`() = with(testSafeCoroutineExecutorScope) {
        handler.runWith(Intent.OnCounterChange(5L))
        testDispatcher.scheduler.runCurrent()

        assertContains(dispatchedMessages, Message.CounterChanged(5L))
    }

    @Test
    fun `Message CounterErrorChanged null dispatched when counter is valid`() = with(testSafeCoroutineExecutorScope) {
        handler.runWith(Intent.OnCounterChange(5L))
        testDispatcher.scheduler.runCurrent()

        assertContains(dispatchedMessages, Message.CounterErrorChanged(null))
    }

    @Test
    fun `Message CounterChanged null is dispatched when field is emptied`() = with(testSafeCoroutineExecutorScope) {
        handler.runWith(Intent.OnCounterChange(null))
        testDispatcher.scheduler.runCurrent()

        assertContains(dispatchedMessages, Message.CounterChanged(null))
    }

    @Test
    fun `Message CounterErrorChanged Empty dispatched when field is emptied`() = with(testSafeCoroutineExecutorScope) {
        handler.runWith(Intent.OnCounterChange(null))
        testDispatcher.scheduler.runCurrent()

        assertContains(dispatchedMessages, Message.CounterErrorChanged(CounterError.Empty))
    }

    @Test
    fun `Message CounterErrorChanged OutOfRange dispatched when counter does not fit into Int`() =
        with(testSafeCoroutineExecutorScope) {
            handler.runWith(Intent.OnCounterChange(2_147_483_648L))
            testDispatcher.scheduler.runCurrent()

            assertContains(
                dispatchedMessages,
                Message.CounterErrorChanged(CounterError.OutOfRange(min = 0L, max = 2_147_483_647L)),
            )
        }
}
