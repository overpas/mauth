package by.overpas.mauth.feature.accounts.list

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.feature.accounts.di.AccountsScope
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineBootstrapper
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher

internal object AccountListStore {

    internal val reducer: State.(Message) -> State = { message ->
        when (message) {
            is Message.AccountsUpdated -> {
                copy(
                    items = message.items,
                    foundItems = message.items.search(query),
                    isLoaded = true,
                    hasAccounts = message.items.isNotEmpty(),
                    isSearching = message.items.isNotEmpty() && query.isNotBlank(),
                )
            }

            is Message.SearchQueryChanged -> {
                copy(
                    query = message.query,
                    trimmedQuery = message.query.trim(),
                    foundItems = items.search(message.query),
                    isSearching = items.isNotEmpty() && message.query.isNotBlank(),
                )
            }
        }
    }

    internal sealed interface Intent {

        data class OnAccountClick(val accountId: String) : Intent

        data object OnAddClick : Intent

        data class OnSearchQueryChange(val query: String) : Intent

        data object OnSearchClear : Intent
    }

    internal sealed interface Action {

        data object Load : Action
    }

    internal sealed interface Message {

        data class AccountsUpdated(val items: List<AccountItem>) : Message

        data class SearchQueryChanged(val query: String) : Message
    }

    internal sealed interface Label {

        data object NavigateToAddManually : Label

        data class Notify(val notification: AccountsNotification) : Label
    }

    internal data class State(
        val items: List<AccountItem> = emptyList(),
        val query: String = "",
        val trimmedQuery: String = "",
        val foundItems: List<AccountItem> = emptyList(),
        val isLoaded: Boolean = false,
        val hasAccounts: Boolean = false,
        val isSearching: Boolean = false,
    )

    @Inject
    @ContributesBinding(AccountsScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        @MainDispatcher
        private val mainDispatcher: CoroutineDispatcher,
        private val executorFactory: AccountListExecutorFactory,
    ) : AccountListStoreFactory {

        override fun create(autoInit: Boolean): Store<Intent, State, Label> =
            storeFactory.create(
                name = AccountListStore::class.qualifiedName,
                autoInit = autoInit,
                initialState = State(),
                bootstrapper = coroutineBootstrapper(mainDispatcher) {
                    dispatch(Action.Load)
                },
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
