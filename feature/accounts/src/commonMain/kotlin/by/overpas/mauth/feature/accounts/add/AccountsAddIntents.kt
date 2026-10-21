package by.overpas.mauth.feature.accounts.add

import by.overpas.mauth.feature.accounts.AccountsAddComponent

internal class AccountsAddIntents(private val send: (AccountAddStore.Intent) -> Unit) : AccountsAddComponent {

    override fun onNewAccountClick() {
        send(AccountAddStore.Intent.OnAddButtonClick)
    }

    override fun onNewAccountMenuDismiss() {
        send(AccountAddStore.Intent.OnAddMenuDismiss)
    }

    override fun onScanClick() {
        send(AccountAddStore.Intent.OnScanClick)
    }

    override fun onEnterManuallyClick() {
        send(AccountAddStore.Intent.OnEnterManuallyClick)
    }

    override fun onCameraSheetDismiss() {
        send(AccountAddStore.Intent.OnCameraSheetDismiss)
    }

    override fun onUseCameraClick() {
        send(AccountAddStore.Intent.OnUseCameraClick)
    }

    override fun onCameraAccessResult(isGranted: Boolean) {
        send(AccountAddStore.Intent.OnCameraAccessResult(isGranted))
    }

    override fun onOpenSettingsClick() {
        send(AccountAddStore.Intent.OnOpenSettingsClick)
    }
}
