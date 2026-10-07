package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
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
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.stateIn

interface AccountsComponent {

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
    accountsStoreFactory: AccountsStoreFactory,
    private val navigator: AccountsNavigator,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : AccountsComponent,
    ComponentContext by componentContext {

    private val store = instanceKeeper.getStore {
        accountsStoreFactory.create(autoInit = true)
    }

    override val state: StateFlow<AccountsState> =
        store.stateFlow
            .map { storeState ->
                AccountsState(
                    items = storeState.items,
                    isLoaded = storeState.isLoaded,
                    menuAccount = storeState.items.find { item -> item.id == storeState.menuAccountId },
                    confirmationAccount = storeState.items.find { item ->
                        item.id == storeState.confirmationAccountId
                    },
                    toast = storeState.toast?.message,
                )
            }
            .flowOn(computationDispatcher)
            .stateIn(instanceScope, componentSharing, AccountsState(items = emptyList()))

    init {
        lifecycle.doOnCreate {
            store.labels
                .onEach(::handleLabel)
                .launchIn(instanceScope)
        }
    }

    private fun handleLabel(label: AccountsStore.Label) {
        when (label) {
            AccountsStore.Label.NavigateToAddManually -> {
                navigator.navigateToAddManually()
            }
        }
    }

    override fun onAccountClick(accountId: String) {
        store.accept(AccountsStore.Intent.OnAccountClick(accountId))
    }

    override fun onAccountLongClick(accountId: String) {
        store.accept(AccountsStore.Intent.OnAccountLongClick(accountId))
    }

    override fun onMenuDismiss() {
        store.accept(AccountsStore.Intent.OnMenuDismiss)
    }

    override fun onNextCodeClick() {
        store.accept(AccountsStore.Intent.OnNextCodeClick)
    }

    override fun onEditClick() {
        store.accept(AccountsStore.Intent.OnEditClick)
    }

    override fun onRemoveClick() {
        store.accept(AccountsStore.Intent.OnRemoveClick)
    }

    override fun onRemoveConfirm() {
        store.accept(AccountsStore.Intent.OnRemoveConfirm)
    }

    override fun onRemoveCancel() {
        store.accept(AccountsStore.Intent.OnRemoveCancel)
    }

    override fun onAddClick() {
        store.accept(AccountsStore.Intent.OnAddClick)
    }

    @AssistedFactory
    internal abstract class Factory : AccountsComponent.Factory {

        abstract override fun create(componentContext: ComponentContext): DefaultAccountsComponent
    }
}
