package by.overpas.mauth.feature.lock

import by.overpas.mauth.feature.lock.di.LockFlowDependencies

class FakeLockFlowDependencies(
    override val appLockSettingsNavigator: AppLockSettingsNavigator =
        FakeAppLockSettingsNavigator(),
) : LockFlowDependencies
