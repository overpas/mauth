package by.overpas.mauth.core.kotlinx.di

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import kotlin.time.Clock
import kotlin.time.Instant

@BindingContainer
@ContributesTo(AppScope::class)
object KotlinxProviders {

    @Provides
    fun currentTimeInstant(): Instant =
        Clock.System.now()
}
