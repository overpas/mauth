package by.overpas.mauth.nav

import by.overpas.mauth.DefaultRootComponent.Config
import by.overpas.mauth.di.RootScope
import by.overpas.mauth.feature.main.menu.MainMenuNavigator
import com.arkivanov.decompose.router.stack.StackNavigation
import com.arkivanov.decompose.router.stack.bringToFront
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@Inject
@ContributesBinding(RootScope::class)
internal class RootMainMenuNavigator(
    private val stackNavigation: StackNavigation<Config>,
) : MainMenuNavigator {

    override fun navigateToAddManually() {
        stackNavigation.bringToFront(Config.AddManual)
    }
}
