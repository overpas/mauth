package by.overpass.mauth.core.db.di

import dev.zacsweers.metro.Provides
import java.util.Properties

internal interface JvmDbProviders {

    @Provides
    fun systemProperties(): Properties =
        System.getProperties()
}
