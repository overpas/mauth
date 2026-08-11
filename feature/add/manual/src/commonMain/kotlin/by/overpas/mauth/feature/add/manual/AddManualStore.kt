package by.overpas.mauth.feature.add.manual

import by.overpas.mauth.feature.add.manual.di.AddManualScope
import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

object AddManualStore {

    data class State(
        val name: String = "",
        val issuer: String = "",
        val secret: String = "",
    )

    sealed class Intent {

        data class OnNameChange(val name: String) : Intent()

        data class OnIssuerChange(val issuer: String) : Intent()

        data class OnSecretChange(val secret: String) : Intent()
    }

    internal sealed class Message {

        data class NameChanged(val name: String) : Message()

        data class IssuerChanged(val issuer: String) : Message()

        data class SecretChanged(val secret: String) : Message()
    }

    internal val reducer = Reducer<State, Message> { msg ->
        when (msg) {
            is Message.NameChanged -> copy(name = msg.name)
            is Message.IssuerChanged -> copy(issuer = msg.issuer)
            is Message.SecretChanged -> copy(secret = msg.secret)
        }
    }

    @Inject
    @ContributesBinding(AddManualScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: AddManualExecutorFactory,
    ) : AddManualStoreFactory {

        override fun create(): Store<Intent, State, Nothing> {
            return storeFactory.create(
                name = "AddManualStore",
                initialState = State(),
                executorFactory = executorFactory,
                reducer = reducer,
            )
        }
    }
}
