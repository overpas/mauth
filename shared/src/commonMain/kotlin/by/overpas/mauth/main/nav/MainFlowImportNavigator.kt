package by.overpas.mauth.main.nav

import by.overpas.mauth.feature.add.importing.ImportNavigator
import by.overpas.mauth.main.DefaultMainFlowComponent.Config
import by.overpas.mauth.main.MainFlowComponent
import by.overpas.mauth.main.MainFlowNavigator
import by.overpas.mauth.main.di.MainFlowScope
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.replaceCurrent
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@Inject
@ContributesBinding(MainFlowScope::class)
internal class MainFlowImportNavigator(
    private val stackNavigation: StackNavigation<Config>,
    private val mainFlowNavigator: Lazy<MainFlowNavigator>,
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

    override fun onImported(count: Int) {
        stackNavigation.pop {
            val child = mainFlowNavigator.value.stack.value
                .active
                .instance
            if (child is MainFlowComponent.Child.Accounts) {
                child.component.onImported(count)
            }
        }
    }
}
