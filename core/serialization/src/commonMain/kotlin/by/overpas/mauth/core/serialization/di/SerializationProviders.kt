package by.overpas.mauth.core.serialization.di

import by.overpas.mauth.core.serialization.JsonCodec
import by.overpas.mauth.core.serialization.KotlinxJsonCodec
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

@BindingContainer
@ContributesTo(AppScope::class)
object SerializationProviders {

    @Provides
    @SingleIn(AppScope::class)
    internal fun jsonCodec(): JsonCodec =
        KotlinxJsonCodec()
}
