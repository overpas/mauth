package by.overpas.mauth.feature.lock

import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.core.lock.AppLockState
import com.arkivanov.essenty.lifecycle.Lifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeAppLock(initialState: AppLockState = AppLockState.Locked) : AppLock {

    private val mutableState = MutableStateFlow(initialState)

    val enabledChanges = mutableListOf<Boolean>()

    override val state: StateFlow<AppLockState> =
        mutableState

    override suspend fun runWith(lifecycle: Lifecycle) =
        Unit

    override fun unlock() {
        mutableState.value = AppLockState.Unlocked
    }

    override fun onEnabledChanged(isEnabled: Boolean) {
        enabledChanges.add(isEnabled)
    }

    fun lock() {
        mutableState.value = AppLockState.Locked
    }

    fun check() {
        mutableState.value = AppLockState.Checking
    }
}
