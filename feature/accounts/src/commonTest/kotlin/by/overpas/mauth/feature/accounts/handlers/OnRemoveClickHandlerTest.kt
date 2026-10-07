package by.overpas.mauth.feature.accounts.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.AccountsStore.Action
import by.overpas.mauth.feature.accounts.AccountsStore.Intent
import by.overpas.mauth.feature.accounts.AccountsStore.Label
import by.overpas.mauth.feature.accounts.AccountsStore.Message
import by.overpas.mauth.feature.accounts.AccountsStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains
import kotlin.test.assertEquals

class OnRemoveClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow(State(menuAccountId = "id"))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = OnRemoveClickHandler()

    @Test
    fun `Message ConfirmationOpened dispatched with the menu account id`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.ConfirmationOpened(accountId = "id")

            sut.runWith(Intent.OnRemoveClick)

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `no confirmation opened without a menu`() =
        with(testSafeCoroutineExecutorScope) {
            stateFlow.value = State(menuAccountId = null)
            val expected = emptyList<Message>()

            sut.runWith(Intent.OnRemoveClick)
            val actual = dispatchedMessages

            assertEquals(expected, actual)
        }
}
