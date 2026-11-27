package by.overpas.mauth.core.lock

import com.arkivanov.essenty.lifecycle.Lifecycle
import kotlinx.coroutines.flow.StateFlow

interface AppLock : AppLockSwitch {

    val state: StateFlow<AppLockState>

    suspend fun runWith(lifecycle: Lifecycle)

    fun unlock()

    suspend fun setOn(isOn: Boolean): Result<Unit>
}
