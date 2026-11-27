package by.overpas.mauth.core.lock

import com.arkivanov.essenty.lifecycle.Lifecycle
import kotlinx.coroutines.flow.StateFlow

interface AppLock {

    val state: StateFlow<AppLockState>

    suspend fun runWith(lifecycle: Lifecycle)

    fun unlock()

    fun onEnabledChanged(isEnabled: Boolean)
}
