package by.overpas.mauth.feature.accounts

import by.overpas.mauth.feature.add.scan.ScanNavigator
import com.arkivanov.decompose.router.slot.SlotNavigation
import com.arkivanov.decompose.router.slot.dismiss

internal class AccountsScanNavigator(
    private val scanNavigation: SlotNavigation<AccountsScanConfig>,
    private val entryNavigator: AccountsEntryNavigator,
) : ScanNavigator {

    override fun onAccountAdded(accountId: String) {
        scanNavigation.dismiss()
        entryNavigator.onAccountAdded(accountId)
    }

    override fun navigateToAddManually() {
        scanNavigation.dismiss()
        entryNavigator.navigateToAddManually()
    }

    override fun close() {
        scanNavigation.dismiss()
    }
}
