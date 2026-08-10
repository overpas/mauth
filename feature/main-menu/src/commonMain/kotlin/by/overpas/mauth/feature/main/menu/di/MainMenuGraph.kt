package by.overpas.mauth.feature.main.menu.di

import by.overpas.mauth.feature.main.menu.MainMenuComponent
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(scope = MainMenuScope::class, bindingContainers = [MainMenuBindings::class])
interface MainMenuGraph {

    val componentFactory: MainMenuComponent.Factory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Includes dependencies: MainMenuAppDependencies,
            @Includes rootDependencies: MainMenuRootDependencies,
        ): MainMenuGraph
    }
}
