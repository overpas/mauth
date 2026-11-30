package by.overpas.mauth.feature.accounts.notification.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Action
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Intent
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Message
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class PostNotificationHandler :
    IntentHandler<State, Message, Action, Nothing, Intent.Post> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Nothing>.handle(
        event: Intent.Post,
    ) {
        forward(Action.Post(event.content))
    }
}
