package by.overpas.mauth.feature.lock

import by.overpas.mauth.feature.lock.di.LockRootDependencies

class FakeLockRootDependencies(
    override val appLockSettingsNavigator: AppLockSettingsNavigator =
        FakeAppLockSettingsNavigator(),
) : LockRootDependencies
