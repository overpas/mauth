package by.overpas.mauth.core.lock.di

import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.core.lock.AppLockSwitch
import by.overpas.mauth.core.lock.DefaultAppLock
import by.overpas.mauth.core.lock.LockSettings
import by.overpas.mauth.core.lock.SecureLockSettings
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.Provides

@BindingContainer
@ContributesTo(AppScope::class)
object LockProviders {

    @Provides
    internal fun app(defaultAppLock: DefaultAppLock): AppLock =
        defaultAppLock

    @Provides
    internal fun appSwitch(defaultAppLock: DefaultAppLock): AppLockSwitch =
        defaultAppLock

    @Provides
    internal fun settings(secureLockSettings: SecureLockSettings): LockSettings =
        secureLockSettings
}
