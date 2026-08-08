package by.overpas.mauth.feature.main.menu.di

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.main.menu.DefaultMainMenuComponent
import by.overpas.mauth.feature.main.menu.MainMenuComponent
import by.overpas.mauth.feature.main.menu.MainMenuStore.Intent
import by.overpas.mauth.feature.main.menu.MainMenuStore.Label
import by.overpas.mauth.feature.main.menu.OnAddClickHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

@BindingContainer
internal abstract class MainMenuBindings {

    @Binds
    abstract val DefaultMainMenuComponent.Factory.bind: MainMenuComponent.Factory

    @Binds
    @IntoMap
    @ClassKey(Intent.OnAddClicked::class)
    abstract val OnAddClickHandler.bind: IntentHandler<Unit, Nothing, Nothing, Label, Intent>
}
