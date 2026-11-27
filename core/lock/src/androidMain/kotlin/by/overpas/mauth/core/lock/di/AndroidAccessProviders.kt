package by.overpas.mauth.core.lock.di

import by.overpas.mauth.core.lock.AndroidScreenLock
import by.overpas.mauth.core.lock.ScreenLock
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object AndroidAccessProviders {

    @Provides
    internal fun screenLock(androidScreenLock: AndroidScreenLock): ScreenLock =
        androidScreenLock
}
