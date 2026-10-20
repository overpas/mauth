package by.overpas.mauth.feature.accounts

import by.overpas.mauth.feature.add.scan.ScanNavigator
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.dismiss

internal class AccountsScanNavigator(
    private val scanNavigation: SlotNavigation<AccountsScanConfig>,
    private val onAccountAdded: (String) -> Unit,
    private val navigateToAddManually: () -> Unit,
) : ScanNavigator {

    override fun onAccountAdded(accountId: String) {
        scanNavigation.dismiss()
        onAccountAdded.invoke(accountId)
    }

    override fun navigateToAddManually() {
        scanNavigation.dismiss()
        navigateToAddManually.invoke()
    }

    override fun close() {
        scanNavigation.dismiss()
    }
}
