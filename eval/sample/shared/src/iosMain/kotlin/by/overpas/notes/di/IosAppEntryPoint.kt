package by.overpas.notes.di

import by.overpas.mauth.core.platform.di.IosPlatformGraph
import dev.zacsweers.metro.createGraph

fun createIosAppEntryPoint(): AppEntryPoint =
    createGraph<IosPlatformGraph>().createAppEntryPoint()
