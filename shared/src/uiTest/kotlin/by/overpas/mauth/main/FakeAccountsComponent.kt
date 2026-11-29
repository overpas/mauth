package by.overpas.mauth.main

import by.overpas.mauth.feature.accounts.AccountsComponent
import by.overpas.mauth.feature.accounts.AccountsState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeAccountsComponent : AccountsComponent {

    override val state: StateFlow<AccountsState> = MutableStateFlow(
        AccountsState(items = emptyList(), isLoaded = true),
    )

    val addedAccountIds: List<String>
        field = mutableListOf()

    val importedCounts: List<Int>
        field = mutableListOf()

    override fun onAccountClick(accountId: String) =
        Unit

    override fun onAccountLongClick(accountId: String) =
        Unit

    override fun onDismiss() =
        Unit

    override fun onNextCodeClick() =
        Unit

    override fun onEditClick() =
        Unit

    override fun onRemoveClick() =
        Unit

    override fun onRemoveConfirm() =
        Unit

    override fun onRemoveCancel() =
        Unit

    override fun onMenuClick() =
        Unit

    override fun onMenuDismiss() =
        Unit

    override fun onExportClick() =
        Unit

    override fun onSyncClick() =
        Unit

    override fun onAppLockClick() =
        Unit

    override fun onQueryChange(query: String) =
        Unit

    override fun onClear() =
        Unit

    override fun onAccountAdded(accountId: String) {
        addedAccountIds += accountId
    }

    override fun onImported(count: Int) {
        importedCounts += count
    }
}
