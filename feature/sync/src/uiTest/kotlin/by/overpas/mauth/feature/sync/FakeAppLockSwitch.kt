package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.lock.AppLockSwitch

class FakeAppLockSwitch(private val isOn: Boolean = false) : AppLockSwitch {

    override suspend fun isOn(): Boolean =
        isOn
}
