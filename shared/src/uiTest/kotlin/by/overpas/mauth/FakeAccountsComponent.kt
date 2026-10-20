package by.overpas.mauth

import by.overpas.mauth.feature.accounts.AccountsComponent
import by.overpas.mauth.feature.accounts.AccountsEntryComponent
import by.overpas.mauth.feature.accounts.AccountsState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeAccountsComponent : AccountsComponent {

    override val state: StateFlow<AccountsState> = MutableStateFlow(AccountsState(items = emptyList(), isLoaded = true))

    override val entry: AccountsEntryComponent = FakeAccountsEntryComponent()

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

    override fun onAddClick() =
        Unit

    override fun onQueryChange(query: String) =
        Unit

    override fun onClear() =
        Unit
}
