package by.overpas.mauth.feature.accounts.image.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Action
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Label
import by.overpas.mauth.feature.accounts.image.AccountImageStore.Message
import by.overpas.mauth.feature.accounts.image.AccountImageStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertEquals

class ShowReadingHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = MutableStateFlow(State(isReading = true)),
            context = testDispatcher,
        )
    private val sut = ShowReadingHandler()

    @Test
    fun `reading is shown after 300 ms`() =
        runTest(testDispatcher) {
            with(testSafeCoroutineExecutorScope) {
                val expected = listOf(Message.ReadingShown(1))

                sut.runWith(Action.ShowReading(1))
                testScheduler.advanceTimeBy(301L)
                testScheduler.runCurrent()
                val actual = dispatchedMessages

                assertEquals(expected, actual)
            }
        }

    @Test
    fun `reading is not shown before 300 ms`() =
        runTest(testDispatcher) {
            with(testSafeCoroutineExecutorScope) {
                val expected = emptyList<Message>()

                sut.runWith(Action.ShowReading(1))
                testScheduler.advanceTimeBy(299L)
                testScheduler.runCurrent()
                val actual = dispatchedMessages

                assertEquals(expected, actual)
            }
        }
}
