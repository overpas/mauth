package by.overpas.mauth.core.lock.di

import by.overpas.mauth.core.lock.JvmScreenLock
import by.overpas.mauth.core.lock.ScreenLock
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object JvmAccessProviders {

    @Provides
    internal fun screenLock(jvmScreenLock: JvmScreenLock): ScreenLock =
        jvmScreenLock
}
