package by.overpas.mauth.feature.lock.unlock

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.lock.prompt.DeviceAuthResult
import by.overpas.mauth.feature.lock.di.LockScreenScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineBootstrapper
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher

internal object LockScreenStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            is Message.CheckingChanged -> copy(isChecking = message.isChecking)
            is Message.ScreenLockChanged -> copy(hasScreenLock = message.hasScreenLock)
            Message.PromptRequested -> copy(isPromptRequested = true)
            Message.PromptAnswered -> copy(isPromptRequested = false)
        }
    }

    internal sealed interface Intent {

        data object OnStart : Intent

        data object OnUnlockClick : Intent

        data class OnPromptResult(val result: DeviceAuthResult) : Intent

        data object OnOpenSettingsClick : Intent
    }

    internal sealed interface Action {

        data object ObserveAppLock : Action

        data object CheckScreenLock : Action
    }

    internal sealed interface Message {

        data class CheckingChanged(val isChecking: Boolean) : Message

        data class ScreenLockChanged(val hasScreenLock: Boolean) : Message

        data object PromptRequested : Message

        data object PromptAnswered : Message
    }

    internal data class State(
        val isChecking: Boolean = true,
        val hasScreenLock: Boolean = true,
        val isPromptRequested: Boolean = false,
    )

    @Inject
    @ContributesBinding(LockScreenScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: LockScreenExecutorFactory,
        @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
    ) : LockScreenStoreFactory {

        override fun create(): Store<Intent, State, Nothing> =
            storeFactory.create(
                name = LockScreenStore::class.qualifiedName,
                initialState = State(),
                bootstrapper = coroutineBootstrapper(mainDispatcher) {
                    dispatch(Action.ObserveAppLock)
                },
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
