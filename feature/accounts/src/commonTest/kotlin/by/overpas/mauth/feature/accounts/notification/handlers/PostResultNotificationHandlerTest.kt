package by.overpas.mauth.feature.accounts.notification.handlers

import by.overpas.mauth.core.arch.mvi.TestSafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Action
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Message
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Notification
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.State
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlin.test.Test
import kotlin.test.assertContains

class PostResultNotificationHandlerTest {

    private val testDispatcher = StandardTestDispatcher()
    private val stateFlow = MutableStateFlow(State(lastNotificationId = 4L))
    private val testSafeCoroutineExecutorScope =
        TestSafeCoroutineExecutorScope<State, Message, Action, Nothing>(
            stateFlow = stateFlow,
            context = testDispatcher,
        )
    private val sut = PostResultNotificationHandler()

    @Test
    fun `the notification is posted with the next id`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Message.NotificationPosted(
                Notification(id = 5L, content = AccountsNotification.AccountAdded("github-id")),
            )

            sut.runWith(Action.Post(AccountsNotification.AccountAdded("github-id")))

            assertContains(dispatchedMessages, expected)
        }

    @Test
    fun `the notification is scheduled to expire`() =
        with(testSafeCoroutineExecutorScope) {
            val expected = Action.Expire(notificationId = 5L)

            sut.runWith(Action.Post(AccountsNotification.AccountAdded("github-id")))

            assertContains(forwardedActions, expected)
        }
}
