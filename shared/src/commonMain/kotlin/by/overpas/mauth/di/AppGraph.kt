package by.overpas.mauth.di

import by.overpas.mauth.RootComponent
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides

@DependencyGraph(AppScope::class)
interface AppGraph {

    val rootComponent: RootComponent

    @DependencyGraph.Factory
    interface Factory {

        fun create(
            @Provides componentContext: ComponentContext,
        ): AppGraph
    }
}
