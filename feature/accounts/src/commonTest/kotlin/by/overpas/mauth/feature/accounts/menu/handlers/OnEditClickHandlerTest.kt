package by.overpas.mauth.feature.accounts.menu.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.Intent
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.Label
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.Message
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore.State
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

class OnEditClickHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow(State(menuAccountId = "id"))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Nothing, Label>(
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
    fun `the coming soon notification is published`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Label.Notify(AccountsNotification.EditComingSoon)

            sut.runWith(Intent.OnEditClick)

            assertContains(publishedLabels, expected)
        }
}
