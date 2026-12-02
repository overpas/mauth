package by.overpas.mauth.core.lock.di

import by.overpas.mauth.core.lock.screen.JvmScreenLock
import by.overpas.mauth.core.lock.screen.ScreenLock
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import kotlin.time.TimeSource

@BindingContainer
@ContributesTo(AppScope::class)
object JvmLockProviders {

    @Provides
    internal fun screen(jvmScreenLock: JvmScreenLock): ScreenLock =
        jvmScreenLock

    @Provides
    internal fun time(): TimeSource =
        TimeSource.Monotonic
}
