package by.overpas.mauth.di

import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.platform.PlatformApi
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Includes
import dev.zacsweers.metro.Provides
import kotlinx.coroutines.CoroutineDispatcher

@DependencyGraph(AppScope::class)
internal interface AppGraph :
    AppEntryPoint,
    AppGraphProviders {

    @DependencyGraph.Factory
    interface Factory {

        fun create(
            @Includes platformApi: PlatformApi,
            @Provides @IoDispatcher ioDispatcher: CoroutineDispatcher,
        ): AppGraph
    }
}
