package by.overpas.mauth.feature.accounts.menu.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.Intent
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.Label
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.Message
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.State
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

class OnAccountLongClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow(State())
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = OnAccountLongClickHandler()

    @Test
    fun `Message MenuOpened dispatched with the long clicked account id`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.MenuOpened(accountId = "id")

            sut.runWith(Intent.OnAccountLongClick(accountId = "id"))

            assertContains(dispatchedMessages, expected)
        }
}
