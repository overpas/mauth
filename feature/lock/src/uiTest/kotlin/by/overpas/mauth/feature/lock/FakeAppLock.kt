package by.overpas.mauth.feature.lock

import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.core.lock.AppLockState
import com.arkivanov.essenty.lifecycle.Lifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class FakeAppLock(
    initialState: AppLockState = AppLockState.Locked,
    var isEnabled: Boolean = false,
    private val writeFailure: Throwable? = null,
) : AppLock {

    private val mutableState = MutableStateFlow(initialState)

    val enabledChanges = mutableListOf<Boolean>()

    override val state: StateFlow<AppLockState> =
        mutableState

    override suspend fun runWith(lifecycle: Lifecycle) =
        Unit

    override fun unlock() {
        mutableState.value = AppLockState.Unlocked
    }

    override suspend fun isOn(): Boolean =
        isEnabled

    override suspend fun setEnabled(isEnabled: Boolean): Result<Unit> =
        writeFailure?.let { failure -> Result.failure(failure) }
            ?: Result.success(Unit).also {
                enabledChanges.add(isEnabled)
                this.isEnabled = isEnabled
            }

    fun lock() {
        mutableState.value = AppLockState.Locked
    }

    fun check() {
        mutableState.value = AppLockState.Checking
    }
}
