package by.overpas.mauth.di

import by.overpas.mauth.core.platform.PlatformApi
import by.overpas.mauth.core.work.WorkScheduler
import dev.zacsweers.metro.createGraphFactory

interface AppEntryPoint {

    val rootEntryPointFactory: RootEntryPoint.Factory

    val workScheduler: WorkScheduler
}

fun PlatformApi.createAppEntryPoint(): AppEntryPoint =
    createGraphFactory<AppGraph.Factory>()
        .create(
            platformApi = this,
        )
