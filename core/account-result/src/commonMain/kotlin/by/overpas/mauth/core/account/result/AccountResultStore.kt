package by.overpas.mauth.core.account.result

import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import dev.zacsweers.metro.Inject

object AccountResultStore {

    sealed interface Intent {

        data class Post(val result: AccountResult) : Intent
    }

    sealed interface Label {

        data class Posted(val result: AccountResult) : Label
    }

    data object State

    @Inject
    internal class Factory(
        private val storeFactory: StoreFactory,
        private val executorFactory: AccountResultExecutorFactory,
    ) : AccountResultStoreFactory {

        override fun create(): Store<Intent, State, Label> =
            storeFactory.create(
                name = AccountResultStore::class.qualifiedName,
                initialState = State,
                executorFactory = executorFactory,
            )
    }
}
