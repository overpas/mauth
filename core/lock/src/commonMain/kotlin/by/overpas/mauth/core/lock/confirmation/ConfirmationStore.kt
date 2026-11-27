package by.overpas.mauth.core.lock.confirmation

import by.overpas.mauth.core.lock.DeviceAuthResult
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.Inject

object ConfirmationStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            is Message.PromptRequested -> copy(
                requestKey = message.requestKey,
                isPromptRequested = true,
            )

            Message.RequestCleared -> copy(requestKey = null, isPromptRequested = false)
        }
    }

    sealed interface Intent {

        data class OnRequest(val requestKey: String) : Intent

        data class OnPromptResult(val result: DeviceAuthResult) : Intent
    }

    internal sealed interface Message {

        data class PromptRequested(val requestKey: String) : Message

        data object RequestCleared : Message
    }

    sealed interface Label {

        data class Confirmed(val requestKey: String) : Label
    }

    data class State(
        val requestKey: String? = null,
        val isPromptRequested: Boolean = false,
    )

    @Inject
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: ConfirmationExecutorFactory,
    ) : ConfirmationStoreFactory {

        override fun create(autoInit: Boolean): Store<Intent, State, Label> =
            storeFactory.create(
                name = ConfirmationStore::class.qualifiedName,
                autoInit = autoInit,
                initialState = State(),
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
