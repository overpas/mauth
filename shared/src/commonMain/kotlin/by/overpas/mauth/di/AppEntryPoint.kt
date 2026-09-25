package by.overpas.mauth.di

import by.overpas.mauth.core.platform.PlatformApi
import dev.zacsweers.metro.createGraphFactory

interface AppEntryPoint {

    val rootEntryPointFactory: RootEntryPoint.Factory
}

fun PlatformApi.createAppEntryPoint(): AppEntryPoint =
    createGraphFactory<AppGraph.Factory>()
        .create(
            platformApi = this,
        )
