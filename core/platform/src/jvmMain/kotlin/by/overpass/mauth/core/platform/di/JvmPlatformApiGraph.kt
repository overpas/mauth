package by.overpass.mauth.core.platform.di

import by.overpass.mauth.core.platform.PlatformApi
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import java.util.Properties

@DependencyGraph(AppScope::class)
interface JvmPlatformApiGraph : PlatformApi {

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Provides properties: Properties,
        ): JvmPlatformApiGraph
    }
}
