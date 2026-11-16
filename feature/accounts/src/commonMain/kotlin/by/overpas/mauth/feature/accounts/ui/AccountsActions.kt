package by.overpas.mauth.feature.accounts.ui

import androidx.compose.runtime.Stable

@Stable
internal data class AccountsActions(
    val searchActions: AccountsSearchActions,
    val sheetsActions: AccountsSheetsActions,
    val moreActions: AccountsMoreActions,
)
