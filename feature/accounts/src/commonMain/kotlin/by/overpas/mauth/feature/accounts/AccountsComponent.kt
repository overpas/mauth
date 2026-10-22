package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.feature.accounts.add.AccountAddStore
import by.overpas.mauth.feature.accounts.list.AccountListStore
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.backhandler.BackCallback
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

interface AccountsComponent :
    AccountsListComponent,
    AccountsSearchComponent,
    AccountsMenuComponent,
    AccountsAddComponent {

    val state: StateFlow<AccountsState>

    fun onAccountAdded(accountId: String)

    fun interface Factory {

        fun create(componentContext: ComponentContext): AccountsComponent
    }
}

@AssistedInject
internal class DefaultAccountsComponent(
    @Assisted componentContext: ComponentContext,
    storeFactories: AccountsStoreFactories,
    private val navigator: AccountsNavigator,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : AccountsComponent,
    ComponentContext by componentContext {

    private val listStore = instanceKeeper.getStore {
        storeFactories.list.create(autoInit = true)
    }

    private val menuStore = instanceKeeper.getStore {
        storeFactories.menu.create(autoInit = true)
    }

    private val notificationStore = instanceKeeper.getStore {
        storeFactories.notification.create(autoInit = true)
    }

    private val addStore = instanceKeeper.getStore {
        storeFactories.add.create(autoInit = true)
    }

    private val closeAddMenuCallback = BackCallback(isEnabled = false) { onNewAccountMenuDismiss() }

    override val state: StateFlow<AccountsState> =
        combine(
            flow = listStore.stateFlow,
            flow2 = menuStore.stateFlow,
            flow3 = notificationStore.stateFlow,
            flow4 = addStore.stateFlow,
        ) { listState, menuState, notificationState, addState ->
            val notification = notificationState.notification?.content
            AccountsState(
                items = listState.foundItems,
                isLoaded = listState.isLoaded,
                hasAccounts = listState.hasAccounts,
                searchQuery = listState.query,
                trimmedSearchQuery = listState.trimmedQuery,
                isSearching = listState.isSearching,
                menuAccount = listState.items.find { item -> item.id == menuState.menuAccountId },
                confirmationAccount = listState.items.find { item -> item.id == menuState.confirmationAccountId },
                notification = notification,
                markedAccountId = (notification as? AccountsNotification.AccountAdded)?.accountId,
                isAddMenuOpen = addState.isMenuOpen,
                addSheet = addState.sheet,
                isCameraAccessRequested = addState.isCameraAccessRequested,
            )
        }
            .flowOn(computationDispatcher)
            .stateIn(instanceScope, componentSharing, AccountsState(items = emptyList()))

    init {
        backHandler.register(closeAddMenuCallback)
        lifecycle.doOnCreate {
            listStore.labels
                .onEach(::handleListLabel)
                .launchIn(instanceScope)
            menuStore.labels
                .onEach(::handleMenuLabel)
                .launchIn(instanceScope)
            addStore.labels
                .onEach(::handleAddLabel)
                .launchIn(instanceScope)
            addStore.stateFlow
                .onEach { addState -> closeAddMenuCallback.isEnabled = addState.isMenuOpen }
                .launchIn(instanceScope)
        }
    }

    private fun handleListLabel(label: AccountListStore.Label) {
        when (label) {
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

    private fun handleAddLabel(label: AccountAddStore.Label) {
        when (label) {
            AccountAddStore.Label.NavigateToAddManually -> {
                navigator.navigateToAddManually()
            }

            AccountAddStore.Label.OpenScanner -> {
                navigator.navigateToScan()
            }
        }
    }

    override fun onAccountClick(accountId: String) {
        listStore.accept(AccountListStore.Intent.OnAccountClick(accountId))
    }

    override fun onAccountLongClick(accountId: String) {
        menuStore.accept(AccountMenuStore.Intent.OnAccountLongClick(accountId))
    }

    override fun onDismiss() {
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

    override fun onQueryChange(query: String) {
        listStore.accept(AccountListStore.Intent.OnSearchQueryChange(query))
    }

    override fun onClear() {
        listStore.accept(AccountListStore.Intent.OnSearchClear)
    }

    override fun onNewAccountClick() {
        addStore.accept(AccountAddStore.Intent.OnAddButtonClick)
    }

    override fun onNewAccountMenuDismiss() {
        addStore.accept(AccountAddStore.Intent.OnAddMenuDismiss)
    }

    override fun onScanClick() {
        addStore.accept(AccountAddStore.Intent.OnScanClick)
    }

    override fun onEnterManuallyClick() {
        addStore.accept(AccountAddStore.Intent.OnEnterManuallyClick)
    }

    override fun onCameraSheetDismiss() {
        addStore.accept(AccountAddStore.Intent.OnCameraSheetDismiss)
    }

    override fun onUseCameraClick() {
        addStore.accept(AccountAddStore.Intent.OnUseCameraClick)
    }

    override fun onCameraAccessResult(isGranted: Boolean) {
        addStore.accept(AccountAddStore.Intent.OnCameraAccessResult(isGranted))
    }

    override fun onOpenSettingsClick() {
        addStore.accept(AccountAddStore.Intent.OnOpenSettingsClick)
    }

    override fun onAccountAdded(accountId: String) {
        notificationStore.accept(AccountNotificationStore.Intent.Post(AccountsNotification.AccountAdded(accountId)))
    }

    @AssistedFactory
    internal abstract class Factory : AccountsComponent.Factory {

        abstract override fun create(componentContext: ComponentContext): DefaultAccountsComponent
    }
}
