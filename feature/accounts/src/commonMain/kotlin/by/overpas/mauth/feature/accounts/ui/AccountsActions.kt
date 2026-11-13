package by.overpas.mauth.feature.accounts.ui

import androidx.compose.runtime.Stable

@Stable
internal data class AccountsActions(
    val onImportClick: () -> Unit,
    val searchActions: AccountsSearchActions,
    val addAccountMenuActions: AddAccountMenuActions,
    val sheetsActions: AccountsSheetsActions,
)
