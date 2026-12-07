package by.overpas.mauth.feature.accounts.notification

import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Message
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Notification
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.State
import kotlin.test.Test
import kotlin.test.assertEquals

class AccountNotificationStoreTest {

    private val sut = AccountNotificationStore.reducer

    @Test
    fun `a posted notification is remembered as the last one`() {
        val state = State()
        val notification = Notification(id = 3L, content = AccountsNotification.CodeCopied("GH"))
        val expected = State(notification = notification, lastNotificationId = 3L)

        val actual = sut(state, Message.NotificationPosted(notification))

        assertEquals(expected, actual)
    }

    @Test
    fun `the expiry of the current notification removes it`() {
        val state = State(
            notification = Notification(id = 3L, content = AccountsNotification.CodeCopied("GH")),
            lastNotificationId = 3L,
        )
        val expected = State(notification = null, lastNotificationId = 3L)

        val actual = sut(state, Message.NotificationExpired(notificationId = 3L))

        assertEquals(expected, actual)
    }

    @Test
    fun `the expiry of an older notification keeps the newer one`() {
        val state = State(
            notification = Notification(id = 4L, content = AccountsNotification.CodeCopied("GH")),
            lastNotificationId = 4L,
        )
        val expected = state

        val actual = sut(state, Message.NotificationExpired(notificationId = 3L))

        assertEquals(expected, actual)
    }
}
