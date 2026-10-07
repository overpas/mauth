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

class OnRemoveCancelHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow(State(confirmationAccountId = "id"))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = OnRemoveCancelHandler()

    @Test
    fun `Message ConfirmationClosed dispatched on OnRemoveCancel Intent`() =
        with(testSafeCoroutineExecutorScope) {
            sut.runWith(Intent.OnRemoveCancel)

            assertContains(dispatchedMessages, Message.ConfirmationClosed)
        }
}
