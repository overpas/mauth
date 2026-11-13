package by.overpas.mauth.feature.accounts.notification

import by.overpas.mauth.feature.accounts.di.AccountsScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

internal object AccountNotificationStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            is Message.NotificationPosted -> {
                copy(
                    notification = message.notification,
                    lastNotificationId = message.notification.id,
                )
            }

            is Message.NotificationExpired -> {
                if (notification?.id == message.notificationId) copy(notification = null) else this
            }
        }
    }

    internal sealed interface Intent {

        data class Post(val content: AccountsNotification) : Intent
    }

    internal sealed interface Action {

        data class Expire(val notificationId: Long) : Action
    }

    internal sealed interface Message {

        data class NotificationPosted(val notification: Notification) : Message

        data class NotificationExpired(val notificationId: Long) : Message
    }

    internal data class Notification(
        val id: Long,
        val content: AccountsNotification,
    )

    internal data class State(
        val notification: Notification? = null,
        val lastNotificationId: Long = 0L,
    )

    @Inject
    @ContributesBinding(AccountsScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: AccountNotificationExecutorFactory,
    ) : AccountNotificationStoreFactory {

        override fun create(autoInit: Boolean): Store<Intent, State, Nothing> =
            storeFactory.create(
                name = AccountNotificationStore::class.qualifiedName,
                autoInit = autoInit,
                initialState = State(),
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
