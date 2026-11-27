package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.lock.AppLockStatus

class FakeAppLockStatus(private val isOn: Boolean = false) : AppLockStatus {

    override suspend fun isOn(): Boolean =
        isOn
}
