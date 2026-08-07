package by.overpas.mauth.core.platform.di

import by.overpas.mauth.core.platform.PlatformApi
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides
import java.io.File
import java.util.Properties

@DependencyGraph(AppScope::class, bindingContainers = [JvmPlatformProviders::class])
interface JvmPlatformApiGraph : PlatformApi {

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Provides properties: Properties,
            @Provides savedStateFile: File,
        ): JvmPlatformApiGraph
    }
}
