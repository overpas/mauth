package by.overpas.mauth.feature.accounts.notification.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Action
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Intent
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Message
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.State
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertEquals

class PostNotificationHandlerTest {

    private val scope = TestSafeCoroutineExecutorScope<State, Message, Action, Nothing>(
        stateFlow = MutableStateFlow(State()),
        context = StandardTestDispatcher(),
    )
    private val sut = PostNotificationHandler()

    @Test
    fun `the notification is forwarded to be shown`() =
        with(scope) {
            val expected = listOf(Action.Show(AccountsNotification.CodeCopied("GitHub")))

            sut.runWith(Intent.Post(AccountsNotification.CodeCopied("GitHub")))
            val actual = forwardedActions

            assertEquals(expected, actual)
        }
}
