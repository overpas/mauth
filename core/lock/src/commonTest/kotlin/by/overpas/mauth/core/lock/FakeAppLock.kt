package by.overpas.mauth.core.lock

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeAppLock(private val isOn: Boolean = false) : AppLock {

    override val state: StateFlow<AppLockState> =
        MutableStateFlow(AppLockState.Unlocked)

    override fun unlock() =
        Unit

    override suspend fun isOn(): Boolean =
        isOn

    override suspend fun setOn(isOn: Boolean): Result<Unit> =
        Result.success(Unit)
}
