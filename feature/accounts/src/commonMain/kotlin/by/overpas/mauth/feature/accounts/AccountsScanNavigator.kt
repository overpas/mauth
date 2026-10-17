package by.overpas.mauth.feature.accounts

import by.overpas.mauth.feature.add.scan.ScanNavigator
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.dismiss

internal class AccountsScanNavigator(
    private val scanNavigation: SlotNavigation<AccountsScanConfig>,
    private val onManualEntry: () -> Unit,
    private val onAdded: (String) -> Unit,
) : ScanNavigator {

    override fun onAccountAdded(accountId: String) {
        scanNavigation.dismiss()
        onAdded(accountId)
    }

    override fun navigateToAddManually() {
        scanNavigation.dismiss()
        onManualEntry()
    }

    override fun close() {
        scanNavigation.dismiss()
    }
}
