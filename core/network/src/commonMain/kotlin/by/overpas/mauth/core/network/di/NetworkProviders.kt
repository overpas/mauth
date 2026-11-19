package by.overpas.mauth.core.network.di

import by.overpas.mauth.core.network.KtorNetworkClient
import by.overpas.mauth.core.network.NetworkClient
import by.overpas.mauth.core.network.platformHttpClient
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@BindingContainer
@ContributesTo(AppScope::class)
object NetworkProviders {

    @Provides
    @SingleIn(AppScope::class)
    internal fun client(): NetworkClient =
        KtorNetworkClient(platformHttpClient())
}
