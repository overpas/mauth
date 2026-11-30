package by.overpas.mauth.core.lock

import kotlinx.coroutines.flow.StateFlow

interface AppLock : AppLockSwitch {

    val state: StateFlow<AppLockState>

    fun unlock()

    suspend fun setOn(isOn: Boolean): Result<Unit>
}
