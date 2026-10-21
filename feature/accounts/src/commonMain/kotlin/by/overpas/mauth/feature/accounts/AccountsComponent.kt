package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.feature.accounts.add.AccountAddStore
import by.overpas.mauth.feature.accounts.add.AccountsAddIntents
import by.overpas.mauth.feature.accounts.list.AccountListStore
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import by.overpas.mauth.feature.add.scan.ScanComponent
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.activate
import com.arkivanov.decompose.router.slot.childSlot
import com.arkivanov.decompose.value.Value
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

    val scanSlot: Value<ChildSlot<*, ScanComponent>>

    fun interface Factory {

        fun create(componentContext: ComponentContext): AccountsComponent
    }
}

@AssistedInject
internal class DefaultAccountsComponent(
    @Assisted componentContext: ComponentContext,
    storeFactories: AccountsStoreFactories,
    scanComponentFactory: ScanComponent.Factory,
    private val navigator: AccountsNavigator,
    @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
) : AccountsComponent,
    AccountsAddComponent by AccountsAddIntents(
        send = componentContext.instanceKeeper.getStore { storeFactories.add.create(autoInit = true) }::accept,
    ),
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

    private val scanNavigation = SlotNavigation<AccountsScanConfig>()

    private val scanNavigator = AccountsScanNavigator(
        scanNavigation = scanNavigation,
        onAccountAdded = { accountId ->
            notificationStore.accept(AccountNotificationStore.Intent.Post(AccountsNotification.AccountAdded(accountId)))
        },
        navigateToAddManually = navigator::navigateToAddManually,
    )

    private val closeAddMenuCallback = BackCallback(isEnabled = false) { onNewAccountMenuDismiss() }

    override val scanSlot: Value<ChildSlot<*, ScanComponent>> = childSlot(
        source = scanNavigation,
        serializer = AccountsScanConfig.serializer(),
        handleBackButton = false,
        childFactory = { _, childContext -> scanComponentFactory.create(childContext, scanNavigator) },
    )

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
                scanNavigation.activate(AccountsScanConfig)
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

    @AssistedFactory
    internal abstract class Factory : AccountsComponent.Factory {

        abstract override fun create(componentContext: ComponentContext): DefaultAccountsComponent
    }
}
