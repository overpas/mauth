package by.overpas.mauth.feature.accounts.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.AccountNotificationStore.Action
import by.overpas.mauth.feature.accounts.AccountNotificationStore.Intent
import by.overpas.mauth.feature.accounts.AccountNotificationStore.Message
import by.overpas.mauth.feature.accounts.AccountNotificationStore.Notification
import by.overpas.mauth.feature.accounts.AccountNotificationStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class PostNotificationHandler : IntentHandler<State, Message, Action, Nothing, Intent.Post> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Nothing>.handle(event: Intent.Post) {
        val notification = Notification(id = state.lastNotificationId + 1, content = event.content)
        dispatch(Message.NotificationPosted(notification))
        forward(Action.Expire(notification.id))
    }
}
