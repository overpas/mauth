package by.overpas.mauth.di

import by.overpas.mauth.DefaultRootComponent
import by.overpas.mauth.RootChildFactory
import by.overpas.mauth.RootNavigator
import by.overpas.mauth.RootStackNavigator
import by.overpas.mauth.feature.add.manual.di.AddManualRootDependencies
import by.overpas.mauth.feature.main.menu.di.MainMenuRootDependencies
import com.arkivanov.decompose.ComponentContext
import com.arkivanov.decompose.router.stack.StackNavigation
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

internal interface RootGraphProviders :
    MainMenuRootDependencies,
    AddManualRootDependencies {

    @Provides
    @SingleIn(RootScope::class)
    fun rootNavigator(
        componentContext: ComponentContext,
        childFactory: RootChildFactory<DefaultRootComponent.Config>,
        stackNavigation: StackNavigation<DefaultRootComponent.Config>,
    ): RootNavigator =
        RootStackNavigator(
            componentContext = componentContext,
            rootGraphProviders = this,
            childFactory = childFactory,
            stackNavigation = stackNavigation,
        )
}
