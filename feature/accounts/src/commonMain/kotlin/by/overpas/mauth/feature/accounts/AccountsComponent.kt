package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.feature.accounts.list.AccountListStore
import by.overpas.mauth.feature.accounts.list.AccountListStoreFactory
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore
import by.overpas.mauth.feature.accounts.menu.AccountMenuStoreFactory
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStoreFactory
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import com.arkivanov.mvikotlin.extensions.coroutines.labels
import com.arkivanov.mvikotlin.extensions.coroutines.stateFlow
import dev.zacsweers.metro.Assisted
import dev.zacsweers.metro.AssistedFactory
import dev.zacsweers.metro.AssistedInject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

interface AccountsComponent : AccountsFinder {

    val state: StateFlow<AccountsState>

    fun onAccountClick(accountId: String)

    fun onAccountLongClick(accountId: String)

    fun onMenuDismiss()

    fun onNextCodeClick()

    fun onEditClick()

    fun onRemoveClick()

    fun onRemoveConfirm()

    fun onRemoveCancel()

    fun onAddClick()

    fun interface Factory {

        fun create(componentContext: ComponentContext): AccountsComponent
    }
}

@AssistedInject
internal class DefaultAccountsComponent(
    @Assisted componentContext: ComponentContext,
    accountListStoreFactory: AccountListStoreFactory,
    accountMenuStoreFactory: AccountMenuStoreFactory,
    accountNotificationStoreFactory: AccountNotificationStoreFactory,
    private val navigator: AccountsNavigator,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : AccountsComponent,
    ComponentContext by componentContext {

    private val listStore = instanceKeeper.getStore {
        accountListStoreFactory.create(autoInit = true)
    }

    private val menuStore = instanceKeeper.getStore {
        accountMenuStoreFactory.create(autoInit = true)
    }

    private val notificationStore = instanceKeeper.getStore {
        accountNotificationStoreFactory.create(autoInit = true)
    }

    override val state: StateFlow<AccountsState> =
        combine(
            listStore.stateFlow,
            menuStore.stateFlow,
            notificationStore.stateFlow,
        ) { listState, menuState, notificationState ->
            AccountsState(
                items = listState.foundItems,
                isLoaded = listState.isLoaded,
                hasAccounts = listState.items.isNotEmpty(),
                searchQuery = listState.query,
                isSearching = listState.items.isNotEmpty() && listState.query.isNotBlank(),
                menuAccount = listState.items.find { item -> item.id == menuState.menuAccountId },
                confirmationAccount = listState.items.find { item -> item.id == menuState.confirmationAccountId },
                notification = notificationState.notification?.content,
            )
        }
            .flowOn(computationDispatcher)
            .stateIn(instanceScope, componentSharing, AccountsState(items = emptyList()))

    init {
        lifecycle.doOnCreate {
            listStore.labels
                .onEach(::handleListLabel)
                .launchIn(instanceScope)
            menuStore.labels
                .onEach(::handleMenuLabel)
                .launchIn(instanceScope)
        }
    }

    private fun handleListLabel(label: AccountListStore.Label) {
        when (label) {
            AccountListStore.Label.NavigateToAddManually -> {
                navigator.navigateToAddManually()
            }

            is AccountListStore.Label.Notify -> {
                notificationStore.accept(AccountNotificationStore.Intent.Post(label.notification))
            }
        }
    }

    private fun handleMenuLabel(label: AccountMenuStore.Label) {
        when (label) {
            is AccountMenuStore.Label.Notify -> {
                notificationStore.accept(AccountNotificationStore.Intent.Post(label.notification))
            }
        }
    }

    override fun onAccountClick(accountId: String) {
        listStore.accept(AccountListStore.Intent.OnAccountClick(accountId))
    }

    override fun onAccountLongClick(accountId: String) {
        menuStore.accept(AccountMenuStore.Intent.OnAccountLongClick(accountId))
    }

    override fun onMenuDismiss() {
        menuStore.accept(AccountMenuStore.Intent.OnMenuDismiss)
    }

    override fun onNextCodeClick() {
        menuStore.accept(AccountMenuStore.Intent.OnNextCodeClick)
    }

    override fun onEditClick() {
        menuStore.accept(AccountMenuStore.Intent.OnEditClick)
    }

    override fun onRemoveClick() {
        menuStore.accept(AccountMenuStore.Intent.OnRemoveClick)
    }

    override fun onRemoveConfirm() {
        menuStore.accept(AccountMenuStore.Intent.OnRemoveConfirm)
    }

    override fun onRemoveCancel() {
        menuStore.accept(AccountMenuStore.Intent.OnRemoveCancel)
    }

    override fun onAddClick() {
        listStore.accept(AccountListStore.Intent.OnAddClick)
    }

    override fun onSearchQueryChange(query: String) {
        listStore.accept(AccountListStore.Intent.OnSearchQueryChange(query))
    }

    override fun onSearchClear() {
        listStore.accept(AccountListStore.Intent.OnSearchClear)
    }

    @AssistedFactory
    internal abstract class Factory : AccountsComponent.Factory {

        abstract override fun create(componentContext: ComponentContext): DefaultAccountsComponent
    }
}
