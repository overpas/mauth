package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.lock.AppLockStatus

class FakeAppLockStatus(private val isOn: Boolean = false) : AppLockStatus {

    override suspend fun isOn(): Boolean =
        isOn
}
