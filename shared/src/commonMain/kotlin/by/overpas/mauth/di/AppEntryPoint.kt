package by.overpas.mauth.di

import by.overpas.mauth.RootComponent
import by.overpas.mauth.core.platform.PlatformApi
import dev.zacsweers.metro.createGraphFactory

interface AppEntryPoint {

    val rootComponentFactory: RootComponent.Factory
}

fun createAppEntryPoint(
    platformApi: PlatformApi,
): AppEntryPoint =
    createGraphFactory<AppGraph.Factory>()
        .create(
            platformApi = platformApi,
        )
