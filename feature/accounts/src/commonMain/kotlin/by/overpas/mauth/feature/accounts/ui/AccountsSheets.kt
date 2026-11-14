package by.overpas.mauth.feature.accounts.ui

import androidx.compose.runtime.Composable
import by.overpas.mauth.feature.accounts.AccountsState
import by.overpas.mauth.feature.accounts.ui.remove.RemoveUi

@Composable
internal fun AccountsSheets(
    state: AccountsState,
    actions: AccountsSheetsActions,
) {
    state.confirmationAccount?.let { account ->
        RemoveUi(
            account = account,
            onConfirm = actions.onRemoveConfirm,
            onCancel = actions.onRemoveCancel,
        )
    }
}
