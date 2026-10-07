package by.overpas.mauth.feature.accounts.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.AccountsStore.Action
import by.overpas.mauth.feature.accounts.AccountsStore.Intent
import by.overpas.mauth.feature.accounts.AccountsStore.Label
import by.overpas.mauth.feature.accounts.AccountsStore.Message
import by.overpas.mauth.feature.accounts.AccountsStore.State
import by.overpas.mauth.feature.accounts.AccountsStore.Toast
import by.overpas.mauth.feature.accounts.AccountsToast
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

class OnEditClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow(State(menuAccountId = "id"))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Label>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = OnEditClickHandler()

    @Test
    fun `Message MenuClosed dispatched on OnEditClick Intent`() =
        with(testSafeCoroutineExecutorScope) {
            sut.runWith(Intent.OnEditClick)

            assertContains(dispatchedMessages, Message.MenuClosed)
        }

    @Test
    fun `the coming soon toast is shown`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.ToastShown(Toast(id = 1L, message = AccountsToast.EditComingSoon))

            sut.runWith(Intent.OnEditClick)

            assertContains(dispatchedMessages, expected)
        }
}
