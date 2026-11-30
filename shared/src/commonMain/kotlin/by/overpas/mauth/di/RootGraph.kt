package by.overpas.mauth.di

import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes
import dev.zacsweers.metro.Provides

@DependencyGraph(RootScope::class, bindingContainers = [RootProviders::class, RootBindings::class])
internal interface RootGraph : RootEntryPoint {

    @DependencyGraph.Factory
    interface Factory {

        fun create(
            @Provides componentContext: ComponentContext,
            @Includes rootDependencies: RootDependencies,
        ): RootGraph
    }
}
