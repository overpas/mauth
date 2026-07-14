package by.overpass.mauth.core.db.di

import android.content.Context
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.DependencyGraph
import dev.zacsweers.metro.Provides

@DependencyGraph(scope = AppScope::class)
internal interface AndroidDbGraph : DbGraph, DbProviders {

    @DependencyGraph.Factory
    fun interface Factory {

        fun create(
            @Provides applicationContext: Context,
        ): AndroidDbGraph
    }
}
