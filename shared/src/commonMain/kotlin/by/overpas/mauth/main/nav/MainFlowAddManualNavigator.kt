package by.overpas.mauth.main.nav

import by.overpas.mauth.feature.add.manual.AddManualNavigator
import by.overpas.mauth.main.DefaultMainFlowComponent.Config
import by.overpas.mauth.main.di.MainFlowScope
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@Inject
@ContributesBinding(MainFlowScope::class)
internal class MainFlowAddManualNavigator(private val stackNavigation: StackNavigation<Config>) :
    AddManualNavigator {

    override fun navigateBack() {
        stackNavigation.pop()
    }
}
