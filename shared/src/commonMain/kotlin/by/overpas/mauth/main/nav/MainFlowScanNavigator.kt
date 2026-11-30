package by.overpas.mauth.main.nav

import by.overpas.mauth.feature.add.scan.ScanNavigator
import by.overpas.mauth.main.DefaultMainFlowComponent.Config
import by.overpas.mauth.main.di.MainFlowScope
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import com.arkivanov.decompose.router.stack.replaceCurrent
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@Inject
@ContributesBinding(MainFlowScope::class)
internal class MainFlowScanNavigator(private val stackNavigation: StackNavigation<Config>) :
    ScanNavigator {

    override fun navigateToAddManually() {
        stackNavigation.replaceCurrent(Config.AddManual)
    }

    override fun close() {
        stackNavigation.pop()
    }
}
