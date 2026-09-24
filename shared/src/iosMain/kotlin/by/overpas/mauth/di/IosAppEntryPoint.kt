package by.overpas.mauth.di

import by.overpas.mauth.core.platform.di.IosPlatformGraph
import dev.zacsweers.metro.createGraph

fun createIosAppEntryPoint(): AppEntryPoint =
    createAppEntryPoint(
        platformApi = createGraph<IosPlatformGraph>(),
    )
