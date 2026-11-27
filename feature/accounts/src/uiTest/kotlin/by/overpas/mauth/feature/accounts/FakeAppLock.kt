package by.overpas.mauth.feature.accounts

import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.core.lock.AppLockState
import com.arkivanov.essenty.lifecycle.Lifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeAppLock(private val isOn: Boolean = false) : AppLock {

    override val state: StateFlow<AppLockState> =
        MutableStateFlow(AppLockState.Unlocked)

    override suspend fun runWith(lifecycle: Lifecycle) =
        Unit

    override fun unlock() =
        Unit

    override suspend fun isOn(): Boolean =
        isOn

    override suspend fun setEnabled(isEnabled: Boolean): Result<Unit> =
        Result.success(Unit)
}
