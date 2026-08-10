package by.overpas.mauth.di

import by.overpas.mauth.core.platform.PlatformApi
import dev.zacsweers.metro.createGraphFactory

interface AppEntryPoint {

    val rootEntryPointFactory: RootEntryPoint.Factory
}

fun createAppEntryPoint(
    platformApi: PlatformApi,
): AppEntryPoint =
    createGraphFactory<AppGraph.Factory>()
        .create(
            platformApi = platformApi,
        )
