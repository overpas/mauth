package by.overpas.mauth.nav

import by.overpas.mauth.feature.main.menu.MainMenuNavigator
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject

@Inject
@ContributesBinding(AppScope::class)
internal class RootMainMenuNavigator : MainMenuNavigator {

    override fun navigateToAddManually() {
        TODO("Not yet implemented")
    }
}
