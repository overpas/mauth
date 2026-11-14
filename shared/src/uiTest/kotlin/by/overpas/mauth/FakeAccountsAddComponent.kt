package by.overpas.mauth

import by.overpas.mauth.feature.accounts.add.AccountsAddComponent
import by.overpas.mauth.feature.accounts.add.AccountsAddState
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
