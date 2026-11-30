package by.overpas.mauth.feature.accounts.notification.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Action
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Message
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Notification
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class PostResultNotificationHandler :
    ActionHandler<State, Message, Action, Nothing, Action.Post> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Nothing>.handle(
        event: Action.Post,
    ) {
        val notification = Notification(id = state.lastNotificationId + 1, content = event.content)
        dispatch(Message.NotificationPosted(notification))
        forward(Action.Expire(notification.id))
    }
}
