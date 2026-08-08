package by.overpas.mauth.feature.main.menu

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.main.menu.MainMenuStore.Intent
import by.overpas.mauth.feature.main.menu.MainMenuStore.Label
import dev.zacsweers.metro.Inject

@Inject
internal class OnAddClickHandler : IntentHandler<Unit, Nothing, Nothing, Label, Intent.OnAddClicked> {

    override fun SafeCoroutineExecutorScope<Unit, Nothing, Nothing, Label>.handle(event: Intent.OnAddClicked) {
        publish(Label.OnNavigateToAddManually)
    }
}
