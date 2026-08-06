package by.overpas.mauth.di

import by.overpas.mauth.RootComponent
import by.overpas.mauth.core.platform.PlatformApi
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.createGraphFactory

interface AppEntryPoint {

    val rootComponent: RootComponent
}

fun createAppEntryPoint(
    componentContext: ComponentContext,
    platformApi: PlatformApi,
): AppEntryPoint =
    createGraphFactory<AppGraph.Factory>()
        .create(
            componentContext = componentContext,
            platformApi = platformApi,
        )
