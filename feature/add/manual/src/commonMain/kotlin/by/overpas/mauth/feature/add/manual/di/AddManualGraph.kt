package by.overpas.mauth.feature.add.manual.di

import by.overpas.mauth.feature.add.manual.AddManualComponent
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes

@DependencyGraph(scope = AddManualScope::class, bindingContainers = [AddManualBindings::class])
interface AddManualGraph {

    val componentFactory: AddManualComponent.Factory

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Includes dependencies: AddManualAppDependencies,
            @Includes rootDependencies: AddManualRootDependencies,
        ): AddManualGraph
    }
}
