package by.overpas.mauth.feature.add.manual.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.manual.AddManualStore.Action
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.SecretError
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

@OptIn(ExperimentalCoroutinesApi::class)
class CheckSecretLengthHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow(State(secret = "JBS"))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = CheckSecretLengthHandler()

    @Test
    fun `Incomplete is dispatched after 1 second when the secret is unchanged`() =
        runTest(testDispatcher) {
            with(testSafeCoroutineExecutorScope) {
                val expected = Message.SecretErrorChanged(SecretError.Incomplete)

                sut.runWith(Action.CheckSecretLength("JBS"))
                testScheduler.advanceTimeBy(1_001L)
                testScheduler.runCurrent()

                assertContains(dispatchedMessages, expected)
            }
        }

    @Test
    fun `nothing is dispatched before 1 second passes`() =
        runTest(testDispatcher) {
            with(testSafeCoroutineExecutorScope) {
                val expected = emptyList<Message>()

                sut.runWith(Action.CheckSecretLength("JBS"))
                testScheduler.advanceTimeBy(999L)
                testScheduler.runCurrent()
                val actual = dispatchedMessages

                assertEquals(expected, actual)
            }
        }

    @Test
    fun `nothing is dispatched when the secret changed`() =
        runTest(testDispatcher) {
            with(testSafeCoroutineExecutorScope) {
                val expected = emptyList<Message>()

                sut.runWith(Action.CheckSecretLength("JBS"))
                stateFlow.value = State(secret = "JBSWY")
                testScheduler.advanceTimeBy(1_001L)
                testScheduler.runCurrent()
                val actual = dispatchedMessages

                assertEquals(expected, actual)
            }
        }
}
