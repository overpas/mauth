package by.overpas.mauth.core.serialization.di

import by.overpas.mauth.core.serialization.JsonCodec
import by.overpas.mauth.core.serialization.KotlinxJsonCodec
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object SerializationProviders {

    @Provides
    internal fun jsonCodec(kotlinxJsonCodec: KotlinxJsonCodec): JsonCodec =
        kotlinxJsonCodec
}
