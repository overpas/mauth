package by.overpas.mauth.di

import by.overpas.mauth.DefaultRootChildFactory
import by.overpas.mauth.DefaultRootComponent
import by.overpas.mauth.RootChildFactory
import by.overpas.mauth.RootComponent
import by.overpas.mauth.feature.main.menu.di.MainMenuDependencies
import by.overpas.mauth.feature.otp.di.OtpDependencies
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

internal interface AppGraphProviders : OtpDependencies, MainMenuDependencies {

    @Provides
    @SingleIn(AppScope::class)
    fun rootChildFactory(): RootChildFactory<Any> =
        DefaultRootChildFactory(this) as RootChildFactory<Any>

    @Provides
    fun rootComponentFactory(factory: DefaultRootComponent.Factory): RootComponent.Factory =
        factory
}
