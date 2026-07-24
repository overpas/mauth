package by.overpas.mauth.di

import by.overpas.mauth.RootComponent
import by.overpass.mauth.core.platform.PlatformApi
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes
import dev.zacsweers.metro.Provides

@DependencyGraph(AppScope::class)
interface AppGraph : AppGraphProviders {

    val rootComponent: RootComponent

    @DependencyGraph.Factory
    interface Factory {

        fun create(
            @Provides componentContext: ComponentContext,
            @Includes platformApi: PlatformApi,
        ): AppGraph
    }
}
