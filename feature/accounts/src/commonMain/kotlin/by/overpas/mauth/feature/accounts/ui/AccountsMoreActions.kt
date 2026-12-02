package by.overpas.mauth.feature.accounts.ui

import androidx.compose.runtime.Stable

@Stable
internal data class AccountsMoreActions(
    val onMoreClick: () -> Unit,
    val onDismiss: () -> Unit,
    val onExportClick: () -> Unit,
    val onSyncClick: () -> Unit,
    val onAppLockSettingsClick: () -> Unit,
)
