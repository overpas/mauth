package by.overpas.mauth

import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.core.lock.AppLockState
import com.arkivanov.essenty.lifecycle.Lifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

internal class FakeAppLock(initialState: AppLockState = AppLockState.Unlocked) : AppLock {

    private val mutableState = MutableStateFlow(initialState)

    override val state: StateFlow<AppLockState> =
        mutableState

    override suspend fun runWith(lifecycle: Lifecycle) =
        Unit

    override fun unlock() {
        mutableState.value = AppLockState.Unlocked
    }

    override suspend fun isOn(): Boolean =
        false

    override suspend fun setEnabled(isEnabled: Boolean): Result<Unit> =
        Result.success(Unit)

    fun lock() {
        mutableState.value = AppLockState.Locked
    }
}
