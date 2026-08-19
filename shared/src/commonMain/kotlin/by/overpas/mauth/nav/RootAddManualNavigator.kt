package by.overpas.mauth.nav

import by.overpas.mauth.DefaultRootComponent.Config
import by.overpas.mauth.di.RootScope
import by.overpas.mauth.feature.add.manual.AddManualNavigator
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.pop
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@Inject
@ContributesBinding(RootScope::class)
internal class RootAddManualNavigator(
    private val stackNavigation: StackNavigation<Config>,
) : AddManualNavigator {

    override fun navigateToMainMenu() {
        stackNavigation.pop()
    }
}
