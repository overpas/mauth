package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.arch.componentSharing
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.instanceScope
import by.overpas.mauth.core.lock.confirmation.ConfirmationRequests
import by.overpas.mauth.feature.accounts.list.AccountListStore
import by.overpas.mauth.feature.accounts.menu.AccountMenuStore
import by.overpas.mauth.feature.accounts.more.MoreMenuStore
import by.overpas.mauth.feature.accounts.notification.AccountNotificationStore
import by.overpas.mauth.feature.accounts.notification.AccountsNotification
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.essenty.lifecycle.doOnCreate
import com.arkivanov.mvikotlin.core.instancekeeper.getStore
import com.arkivanov.mvikotlin.core.store.Store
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

private const val EXPORT_REQUEST_KEY = "export"
private const val REMOVE_REQUEST_KEY = "remove"

interface AccountsComponent :
    AccountsListComponent,
    AccountsSearchComponent,
    AccountsMenuComponent,
    AccountsMoreComponent {

    val state: StateFlow<AccountsState>

    fun onAccountAdded(accountId: String)

    fun onImported(count: Int)

    fun interface Factory {

        fun create(
            componentContext: ComponentContext,
            notificationStore: Store<
                AccountNotificationStore.Intent,
                AccountNotificationStore.State,
                Nothing,
                >,
            confirmationRequests: ConfirmationRequests,
        ): AccountsComponent
    }
}

@AssistedInject
internal class DefaultAccountsComponent(
    @Assisted componentContext: ComponentContext,
    @Assisted
    private val notificationStore: Store<
        AccountNotificationStore.Intent,
        AccountNotificationStore.State,
        Nothing,
        >,
    @Assisted
    private val confirmationRequests: ConfirmationRequests,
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

    private val moreStore = instanceKeeper.getStore {
        storeFactories.more.create(autoInit = true)
    }

    override val state: StateFlow<AccountsState> =
        combine(
            flow = listStore.stateFlow,
            flow2 = menuStore.stateFlow,
            flow3 = notificationStore.stateFlow,
            flow4 = moreStore.stateFlow,
        ) { listState, menuState, notificationState, moreState ->
            val notification = notificationState.notification?.content
            AccountsState(
                items = listState.foundItems,
                isLoaded = listState.isLoaded,
                hasAccounts = listState.hasAccounts,
                searchQuery = listState.query,
                trimmedSearchQuery = listState.trimmedQuery,
                isSearching = listState.isSearching,
                menuAccount = listState.items.find { item -> item.id == menuState.menuAccountId },
                confirmationAccount = listState.items.find { item ->
                    item.id == menuState.confirmationAccountId
                },
                notification = notification,
                markedAccountId = (notification as? AccountsNotification.AccountAdded)?.accountId,
                isMoreMenuOpen = moreState.isMenuOpen,
                isAppLockAvailable = moreState.isAppLockAvailable,
            )
        }
            .flowOn(computationDispatcher)
            .stateIn(
                scope = instanceScope,
                started = componentSharing,
                initialValue = AccountsState(items = emptyList()),
            )

    init {
        lifecycle.doOnCreate {
            listStore.labels
                .onEach(::handleListLabel)
                .launchIn(instanceScope)
            menuStore.labels
                .onEach(::handleMenuLabel)
                .launchIn(instanceScope)
            moreStore.labels
                .onEach(::handleMoreLabel)
                .launchIn(instanceScope)
            confirmationRequests.outcomes
                .onEach(::handleConfirmed)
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

    private fun handleMoreLabel(label: MoreMenuStore.Label) {
        when (label) {
            MoreMenuStore.Label.RequestExportConfirmation -> {
                confirmationRequests.request(EXPORT_REQUEST_KEY)
            }

            MoreMenuStore.Label.NavigateToGoogleDriveSync -> {
                navigator.navigateToGoogleDriveSync()
            }

            MoreMenuStore.Label.NavigateToAppLock -> {
                navigator.navigateToAppLock()
            }
        }
    }

    private fun handleConfirmed(requestKey: String) {
        when (requestKey) {
            EXPORT_REQUEST_KEY -> navigator.navigateToExport()
            REMOVE_REQUEST_KEY -> menuStore.accept(AccountMenuStore.Intent.OnRemoveConfirm)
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
        confirmationRequests.request(REMOVE_REQUEST_KEY)
    }

    override fun onRemoveCancel() {
        menuStore.accept(AccountMenuStore.Intent.OnRemoveCancel)
    }

    override fun onMenuClick() {
        moreStore.accept(MoreMenuStore.Intent.OnMoreClick)
    }

    override fun onMenuDismiss() {
        moreStore.accept(MoreMenuStore.Intent.OnMoreDismiss)
    }

    override fun onExportClick() {
        moreStore.accept(MoreMenuStore.Intent.OnExportClick)
    }

    override fun onSyncClick() {
        moreStore.accept(MoreMenuStore.Intent.OnSyncClick)
    }

    override fun onAppLockClick() {
        moreStore.accept(MoreMenuStore.Intent.OnAppLockClick)
    }

    override fun onQueryChange(query: String) {
        listStore.accept(AccountListStore.Intent.OnSearchQueryChange(query))
    }

    override fun onClear() {
        listStore.accept(AccountListStore.Intent.OnSearchClear)
    }

    override fun onAccountAdded(accountId: String) {
        notificationStore.accept(
            AccountNotificationStore.Intent.Post(AccountsNotification.AccountAdded(accountId)),
        )
    }

    override fun onImported(count: Int) {
        notificationStore.accept(
            AccountNotificationStore.Intent.Post(AccountsNotification.AccountsImported(count)),
        )
    }

    @AssistedFactory
    internal abstract class Factory : AccountsComponent.Factory {

        abstract override fun create(
            componentContext: ComponentContext,
            notificationStore: Store<
                AccountNotificationStore.Intent,
                AccountNotificationStore.State,
                Nothing,
                >,
            confirmationRequests: ConfirmationRequests,
        ): DefaultAccountsComponent
    }
}
