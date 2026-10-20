package by.overpas.mauth

import by.overpas.mauth.feature.accounts.AccountsComponent
import by.overpas.mauth.feature.accounts.AccountsState
import by.overpas.mauth.feature.add.scan.ScanComponent
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeAccountsComponent : AccountsComponent {

    override val state: StateFlow<AccountsState> = MutableStateFlow(AccountsState(items = emptyList(), isLoaded = true))

    override val scanSlot: Value<ChildSlot<*, ScanComponent>> = MutableValue(ChildSlot<Any, ScanComponent>())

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

    override fun onNewAccountClick() =
        Unit

    override fun onNewAccountMenuDismiss() =
        Unit

    override fun onScanClick() =
        Unit

    override fun onEnterManuallyClick() =
        Unit

    override fun onCameraSheetDismiss() =
        Unit

    override fun onUseCameraClick() =
        Unit

    override fun onCameraAccessResult(isGranted: Boolean) =
        Unit

    override fun onOpenSettingsClick() =
        Unit

    override fun onQueryChange(query: String) =
        Unit

    override fun onClear() =
        Unit
}
