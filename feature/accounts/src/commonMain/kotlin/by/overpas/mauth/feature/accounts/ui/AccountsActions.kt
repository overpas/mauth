package by.overpas.mauth.feature.accounts.ui

internal data class AccountsActions(
    val onAccountClick: (String) -> Unit,
    val onAccountLongClick: (String) -> Unit,
    val onMenuDismiss: () -> Unit,
    val onNextCodeClick: () -> Unit,
    val onEditClick: () -> Unit,
    val onRemoveClick: () -> Unit,
    val onRemoveConfirm: () -> Unit,
    val onRemoveCancel: () -> Unit,
)
