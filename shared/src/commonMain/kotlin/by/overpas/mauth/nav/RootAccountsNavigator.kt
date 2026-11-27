package by.overpas.mauth.nav

import by.overpas.mauth.DefaultRootComponent.Config
import by.overpas.mauth.di.RootScope
import by.overpas.mauth.feature.accounts.AccountsNavigator
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.bringToFront
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@Inject
@ContributesBinding(RootScope::class)
internal class RootAccountsNavigator(private val stackNavigation: StackNavigation<Config>) :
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

    override fun navigateToExport() {
        stackNavigation.bringToFront(Config.Export)
    }

    override fun navigateToGoogleDriveSync() {
        stackNavigation.bringToFront(Config.GoogleDriveSync)
    }

    override fun navigateToAppLock() {
        stackNavigation.bringToFront(Config.AppLockSettings)
    }
}
