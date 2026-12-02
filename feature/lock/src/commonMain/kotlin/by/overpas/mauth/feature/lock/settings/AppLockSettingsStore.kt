package by.overpas.mauth.feature.lock.settings

import by.overpas.mauth.core.lock.prompt.DeviceAuthResult
import by.overpas.mauth.feature.lock.di.AppLockSettingsScope
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

internal object AppLockSettingsStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            is Message.StatusLoaded -> copy(
                isOn = message.isOn,
                hasScreenLock = message.hasScreenLock,
            )

            is Message.IsOnChanged -> copy(isOn = message.isOn)

            Message.PromptRequested -> copy(isPromptRequested = true)

            Message.PromptAnswered -> copy(isPromptRequested = false)
        }
    }

    internal sealed interface Intent {

        data object OnResume : Intent

        data object OnSwitchClick : Intent

        data class OnPromptResult(val result: DeviceAuthResult) : Intent

        data object OnOpenSettingsClick : Intent

        data object OnBackClick : Intent
    }

    internal sealed interface Message {

        data class StatusLoaded(
            val isOn: Boolean,
            val hasScreenLock: Boolean,
        ) : Message

        data class IsOnChanged(val isOn: Boolean) : Message

        data object PromptRequested : Message

        data object PromptAnswered : Message
    }

    internal sealed interface Label {

        data object Close : Label
    }

    internal data class State(
        val isOn: Boolean = false,
        val hasScreenLock: Boolean = true,
        val isPromptRequested: Boolean = false,
    )

    @Inject
    @ContributesBinding(AppLockSettingsScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: AppLockSettingsExecutorFactory,
    ) : AppLockSettingsStoreFactory {

        override fun create(): Store<Intent, State, Label> =
            storeFactory.create(
                name = AppLockSettingsStore::class.qualifiedName,
                initialState = State(),
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
