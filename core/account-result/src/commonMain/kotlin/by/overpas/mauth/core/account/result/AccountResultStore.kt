package by.overpas.mauth.core.account.result

import by.overpas.mauth.core.account.result.handlers.PostResultHandler
import by.overpas.mauth.core.arch.mvi.DispatchingHandlerExecutor
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope

object AccountResultStore {

    sealed interface Intent {

        data class Post(val result: AccountResult) : Intent
    }

    sealed interface Label {

        data class Posted(val result: AccountResult) : Label
    }

    data object State

    class Factory(
        private val storeFactory: StoreFactory,
        private val mainDispatcher: CoroutineDispatcher,
    ) {

        fun create(): Store<Intent, State, Label> =
            storeFactory.create(
                name = AccountResultStore::class.qualifiedName,
                initialState = State,
                executorFactory = {
                    DispatchingHandlerExecutor(
                        executionScope = CoroutineScope(mainDispatcher),
                        mainDispatcher = mainDispatcher,
                        intentHandlers = mapOf(Intent.Post::class to PostResultHandler()),
                    )
                },
            )
    }
}
