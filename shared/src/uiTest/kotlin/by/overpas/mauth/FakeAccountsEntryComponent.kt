package by.overpas.mauth

import by.overpas.mauth.feature.accounts.AccountsEntryComponent
import by.overpas.mauth.feature.accounts.AccountsEntryState
import by.overpas.mauth.feature.add.scan.ScanComponent
import com.arkivanov.decompose.router.slot.ChildSlot
import com.arkivanov.decompose.value.MutableValue
import com.arkivanov.decompose.value.Value
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.emptyFlow

internal class FakeAccountsEntryComponent : AccountsEntryComponent {

    override val state: StateFlow<AccountsEntryState> = MutableStateFlow(AccountsEntryState())

    override val scanSlot: Value<ChildSlot<*, ScanComponent>> = MutableValue(ChildSlot<Any, ScanComponent>())

    override val cameraAccessRequests: Flow<Unit> = emptyFlow()

    override fun onAddClick() =
        Unit

    override fun onAddMenuDismiss() =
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
}
