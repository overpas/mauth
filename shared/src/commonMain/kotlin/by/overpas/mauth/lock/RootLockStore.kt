package by.overpas.mauth.lock

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.di.RootScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineBootstrapper
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher

internal object RootLockStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            is Message.AccessBlockedChanged -> copy(isAccessBlocked = message.isAccessBlocked)
        }
    }

    internal sealed interface Action {

        data object ObserveAppLock : Action
    }

    internal sealed interface Message {

        data class AccessBlockedChanged(val isAccessBlocked: Boolean) : Message
    }

    internal data class State(val isAccessBlocked: Boolean)

    @Inject
    @ContributesBinding(RootScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: RootLockExecutorFactory,
        private val appLock: AppLock,
        @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
    ) : RootLockStoreFactory {

        override fun create(autoInit: Boolean): Store<Nothing, State, Nothing> =
            storeFactory.create(
                name = RootLockStore::class.qualifiedName,
                autoInit = autoInit,
                initialState = State(isAccessBlocked = appLock.state.value.isAccessBlocked),
                bootstrapper = coroutineBootstrapper(mainDispatcher) {
                    dispatch(Action.ObserveAppLock)
                },
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
