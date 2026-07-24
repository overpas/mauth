package by.overpass.mauth.core.platform.di

import by.overpass.mauth.core.platform.PlatformApi
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph

@DependencyGraph(AppScope::class)
interface IosPlatformGraph : PlatformApi