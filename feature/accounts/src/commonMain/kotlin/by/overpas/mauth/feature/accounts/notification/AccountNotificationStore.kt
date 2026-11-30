package by.overpas.mauth.feature.accounts.notification

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.feature.accounts.di.AccountsScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineBootstrapper
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher

object AccountNotificationStore {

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

    sealed interface Intent {

        data class Post(val content: AccountsNotification) : Intent
    }

    internal sealed interface Action {

        data class Expire(val notificationId: Long) : Action

        data class Post(val content: AccountsNotification) : Action

        data object ObserveResults : Action
    }

    internal sealed interface Message {

        data class NotificationPosted(val notification: Notification) : Message

        data class NotificationExpired(val notificationId: Long) : Message
    }

    data class Notification(
        val id: Long,
        val content: AccountsNotification,
    )

    data class State(
        val notification: Notification? = null,
        val lastNotificationId: Long = 0L,
    )

    @Inject
    @ContributesBinding(AccountsScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: AccountNotificationExecutorFactory,
        @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
    ) : AccountNotificationStoreFactory {

        override fun create(autoInit: Boolean): Store<Intent, State, Nothing> =
            storeFactory.create(
                name = AccountNotificationStore::class.qualifiedName,
                autoInit = autoInit,
                initialState = State(),
                bootstrapper = coroutineBootstrapper(mainDispatcher) {
                    dispatch(Action.ObserveResults)
                },
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
