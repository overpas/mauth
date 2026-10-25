package by.overpas.mauth.nav

import by.overpas.mauth.DefaultRootComponent.Config
import by.overpas.mauth.RootComponent
import by.overpas.mauth.RootNavigator
import by.overpas.mauth.di.RootScope
import by.overpas.mauth.feature.add.importing.ImportNavigator
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.replaceCurrent
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@Inject
@ContributesBinding(RootScope::class)
internal class RootImportNavigator(
    private val stackNavigation: StackNavigation<Config>,
    private val rootNavigator: Lazy<RootNavigator>,
) : ImportNavigator {

    override fun close() {
        stackNavigation.pop()
    }

    override fun navigateToScan() {
        stackNavigation.replaceCurrent(Config.Scan)
    }

    override fun navigateToAddManually() {
        stackNavigation.replaceCurrent(Config.AddManual)
    }

    override fun onAccountsImported(count: Int) {
        stackNavigation.pop {
            val child = rootNavigator.value.stack.value
                .active
                .instance
            if (child is RootComponent.Child.Accounts) {
                child.component.onImported(count)
            }
        }
    }
}
