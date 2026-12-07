package by.overpas.mauth.main.nav

import by.overpas.mauth.feature.accounts.AccountsNavigator
import by.overpas.mauth.main.MainFlowNavigationStore.Config
import by.overpas.mauth.main.di.MainFlowScope
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.bringToFront
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@Inject
@ContributesBinding(MainFlowScope::class)
internal class MainFlowAccountsNavigator(private val stackNavigation: StackNavigation<Config>) :
    AccountsNavigator {

    override fun navigateToAddManually() {
        stackNavigation.bringToFront(Config.AddManual)
    }

    override fun navigateToScan() {
        stackNavigation.bringToFront(Config.Scan)
    }

    override fun navigateToImport() {
        stackNavigation.bringToFront(Config.Import)
    }

    override fun navigateToEdit(accountId: String) {
        stackNavigation.bringToFront(Config.EditAccount(accountId))
    }

    override fun navigateToExport() {
        stackNavigation.bringToFront(Config.Export)
    }

    override fun navigateToGoogleDriveSync() {
        stackNavigation.bringToFront(Config.GoogleDriveSync)
    }

    override fun navigateToAppLockSettings() {
        stackNavigation.bringToFront(Config.AppLockSettings)
    }
}
