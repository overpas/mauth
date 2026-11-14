package by.overpas.mauth.feature.accounts.ui

import androidx.compose.runtime.Stable

@Stable
internal data class AccountsSheetsActions(
    val onRemoveConfirm: () -> Unit,
    val onRemoveCancel: () -> Unit,
)
