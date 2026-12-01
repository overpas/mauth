package by.overpas.mauth.di

import by.overpas.mauth.RootComponent
import by.overpas.mauth.feature.lock.di.LockAppDependencies
import by.overpas.mauth.main.di.MainFlowAppGraphProviders
import by.overpas.mauth.main.di.MainFlowEntryPoint
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

internal interface AppGraphProviders :
    RootDependencies,
    LockAppDependencies,
    MainFlowAppGraphProviders {

    @Provides
    @SingleIn(AppScope::class)
    fun lockChildBuilder(): LockChildBuilder =
        LockScreenChildBuilder(dependencies = this)

    @Provides
    @SingleIn(AppScope::class)
    fun mainChildBuilder(entryPointFactory: MainFlowEntryPoint.Factory): MainChildBuilder =
        MainChildBuilder { componentContext ->
            RootComponent.Child.Main(entryPointFactory.create(componentContext).mainFlowComponent)
        }

    @Provides
    @SingleIn(AppScope::class)
    fun rootDependencies(): RootDependencies =
        this
}
