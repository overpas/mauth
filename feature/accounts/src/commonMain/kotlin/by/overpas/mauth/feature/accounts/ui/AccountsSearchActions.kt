package by.overpas.mauth.feature.accounts.ui

import androidx.compose.runtime.Stable

@Stable
internal data class AccountsSearchActions(
    val onQueryChange: (String) -> Unit,
    val onClear: () -> Unit,
    val onAccountClick: (String) -> Unit,
    val onAccountLongClick: (String) -> Unit,
    val onMenuDismiss: () -> Unit,
    val onNextCodeClick: () -> Unit,
    val onEditClick: () -> Unit,
    val onRemoveClick: () -> Unit,
)
