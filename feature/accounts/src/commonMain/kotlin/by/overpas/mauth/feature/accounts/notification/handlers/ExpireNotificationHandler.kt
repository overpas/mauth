package by.overpas.mauth.feature.accounts.notification.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Action
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.Message
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.seconds

private val NOTIFICATION_LIFETIME = 2.seconds

@Inject
internal class ExpireNotificationHandler :
    ActionHandler<State, Message, Action, Nothing, Action.Expire> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Nothing>.handle(
        event: Action.Expire,
    ) {
        launch {
            delay(NOTIFICATION_LIFETIME)
            safeDispatch(Message.NotificationExpired(event.notificationId))
        }
    }
}
