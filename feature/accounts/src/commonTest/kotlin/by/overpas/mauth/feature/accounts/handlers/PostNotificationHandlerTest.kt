package by.overpas.mauth.feature.accounts.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.AccountNotificationStore.Action
import by.overpas.mauth.feature.accounts.AccountNotificationStore.Intent
import by.overpas.mauth.feature.accounts.AccountNotificationStore.Message
import by.overpas.mauth.feature.accounts.AccountNotificationStore.Notification
import by.overpas.mauth.feature.accounts.AccountNotificationStore.State
import by.overpas.mauth.feature.accounts.AccountsNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

class PostNotificationHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow(State(lastNotificationId = 4L))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Nothing>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = PostNotificationHandler()

    @Test
    fun `the notification is posted with the next id`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.NotificationPosted(
                Notification(id = 5L, content = AccountsNotification.EditComingSoon),
            )

            sut.runWith(Intent.Post(AccountsNotification.EditComingSoon))

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `the notification is scheduled to expire`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Action.Expire(notificationId = 5L)

            sut.runWith(Intent.Post(AccountsNotification.EditComingSoon))

            assertContains(forwardedActions, expected)
        }
}
