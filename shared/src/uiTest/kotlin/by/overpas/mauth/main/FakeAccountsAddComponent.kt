package by.overpas.mauth.main

import by.overpas.mauth.feature.accounts.AccountsAddComponent
import by.overpas.mauth.feature.accounts.AccountsAddState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeAccountsAddComponent : AccountsAddComponent {

    override val state: StateFlow<AccountsAddState> = MutableStateFlow(AccountsAddState())

    override fun onNewAccountClick() =
        Unit

    override fun onNewAccountMenuDismiss() =
        Unit

    override fun onScanClick() =
        Unit

    override fun onEnterManuallyClick() =
        Unit

    override fun onImportClick() =
        Unit

    override fun onChooseImageClick() =
        Unit
}
