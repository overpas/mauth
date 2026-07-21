package by.overpas.mauth.di

import by.overpas.mauth.DefaultRootChildFactory
import by.overpas.mauth.DefaultRootComponent
import by.overpas.mauth.RootChildFactory
import by.overpas.mauth.RootComponent
import com.arkivanov.decompose.ComponentContext
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@ContributesTo(AppScope::class)
interface AppGraphProviders {

    @Provides
    @SingleIn(AppScope::class)
    fun rootChildFactory(): RootChildFactory<Any> =
        DefaultRootChildFactory() as RootChildFactory<Any>

    @Provides
    fun rootComponent(
        componentContext: ComponentContext,
        rootChildFactory: RootChildFactory<Any>,
    ): RootComponent =
        DefaultRootComponent(
            context = componentContext,
            childFactory = rootChildFactory,
        )
}
