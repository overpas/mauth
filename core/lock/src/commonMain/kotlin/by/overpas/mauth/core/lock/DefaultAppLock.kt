package by.overpas.mauth.core.lock

import by.overpas.mauth.core.arch.di.MainDispatcher
import com.arkivanov.essenty.lifecycle.Lifecycle
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.time.Duration.Companion.seconds
import kotlin.time.Instant

private val RELOCK_AFTER = 30.seconds

@Inject
@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
internal class DefaultAppLock(
    private val lockSettings: LockSettings,
    private val screenLock: ScreenLock,
    private val currentTime: () -> Instant,
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
) : AppLock {

    private val mutableState = MutableStateFlow(AppLockState.Checking)

    private val enabled = MutableStateFlow(true)

    private val stoppedAt = MutableStateFlow<Instant?>(null)

    override val state: StateFlow<AppLockState> =
        mutableState

    override suspend fun runWith(lifecycle: Lifecycle) {
        if (!screenLock.isSupported) {
            mutableState.value = AppLockState.Unlocked
            return
        }
        enabled.value = lockSettings.isEnabled().getOrDefault(true)
        mutableState.value = if (enabled.value) AppLockState.Locked else AppLockState.Unlocked
        withContext(mainDispatcher) {
            val callbacks = object : Lifecycle.Callbacks {

                override fun onStop() {
                    stoppedAt.value = currentTime()
                }

                override fun onStart() {
                    relockIfAwayLong()
                }
            }
            suspendCancellableCoroutine<Unit> { continuation ->
                lifecycle.subscribe(callbacks)
                continuation.invokeOnCancellation { lifecycle.unsubscribe(callbacks) }
            }
        }
    }

    override fun unlock() {
        mutableState.value = AppLockState.Unlocked
    }

    override fun onEnabledChanged(isEnabled: Boolean) {
        enabled.value = isEnabled
    }

    private fun relockIfAwayLong() {
        val stopped = stoppedAt.value ?: return
        stoppedAt.value = null
        val now = currentTime()
        if (enabled.value && (now < stopped || now - stopped >= RELOCK_AFTER)) {
            mutableState.value = AppLockState.Locked
        }
    }
}
