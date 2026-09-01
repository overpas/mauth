package by.overpas.mauth.di

import by.overpas.mauth.DefaultRootComponent
import by.overpas.mauth.DefaultRootChildFactory
import by.overpas.mauth.RootChildFactory
import by.overpas.mauth.feature.add.manual.di.AddManualAppDependencies
import by.overpas.mauth.feature.main.menu.di.MainMenuAppDependencies
import by.overpas.mauth.feature.otp.di.OtpDependencies
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

internal interface AppGraphProviders : RootDependencies,
    OtpDependencies,
    MainMenuAppDependencies,
    AddManualAppDependencies {

    @Provides
    @SingleIn(AppScope::class)
    fun rootChildFactory(): RootChildFactory<DefaultRootComponent.Config> =
        DefaultRootChildFactory(this)

    @Provides
    @SingleIn(AppScope::class)
    fun rootDependencies(): RootDependencies =
        this
}
