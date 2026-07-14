package by.overpass.mauth.core.db.di

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph

@DependencyGraph(scope = AppScope::class)
internal interface JvmDbGraph : DbGraph, DbProviders, JvmDbProviders {


}
