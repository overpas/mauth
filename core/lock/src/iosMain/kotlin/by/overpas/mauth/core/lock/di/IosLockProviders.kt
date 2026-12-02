package by.overpas.mauth.core.lock.di

import by.overpas.mauth.core.lock.BootTimeSource
import by.overpas.mauth.core.lock.screen.IosScreenLock
import by.overpas.mauth.core.lock.screen.ScreenLock
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides
import kotlin.time.TimeSource

@BindingContainer
@ContributesTo(AppScope::class)
object IosLockProviders {

    @Provides
    internal fun screen(iosScreenLock: IosScreenLock): ScreenLock =
        iosScreenLock

    @Provides
    internal fun time(): TimeSource =
        BootTimeSource
}
