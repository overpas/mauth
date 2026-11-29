package by.overpas.mauth.di

import by.overpas.mauth.feature.lock.di.LockAppDependencies
import by.overpas.mauth.main.di.MainFlowAppGraphProviders
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

internal interface AppGraphProviders :
    RootDependencies,
    MainFlowAppGraphProviders,
    LockAppDependencies {

    @Provides
    @SingleIn(AppScope::class)
    fun lockChildBuilder(): LockChildBuilder =
        LockScreenChildBuilder(dependencies = this)

    @Provides
    @SingleIn(AppScope::class)
    fun rootDependencies(): RootDependencies =
        this
}
