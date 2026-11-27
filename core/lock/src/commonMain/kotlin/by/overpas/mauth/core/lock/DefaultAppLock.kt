package by.overpas.mauth.core.lock

import by.overpas.mauth.core.arch.di.MainDispatcher
import com.arkivanov.essenty.lifecycle.Lifecycle
import dev.zacsweers.metro.AppScope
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
internal class DefaultAppLock(
    private val lockSettings: LockSettings,
    private val screenLock: ScreenLock,
    private val currentTime: () -> Instant,
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
) : AppLock {

    private val mutableState = MutableStateFlow(
        if (screenLock.isSupported) AppLockState.Checking else AppLockState.Unlocked,
    )

    private var isOn = true

    private var stoppedAt: Instant? = null

    override val state: StateFlow<AppLockState> =
        mutableState

    override suspend fun runWith(lifecycle: Lifecycle) {
        val isOnAtStart = isOn()
        withContext(mainDispatcher) {
            isOn = isOnAtStart
            mutableState.value = if (isOn) AppLockState.Locked else AppLockState.Unlocked
            val callbacks = object : Lifecycle.Callbacks {

                override fun onStop() {
                    stoppedAt = currentTime()
                }

                override fun onStart() {
                    val stopped = stoppedAt ?: return
                    stoppedAt = null
                    val now = currentTime()
                    if (isOn && (now < stopped || now - stopped >= RELOCK_AFTER)) {
                        mutableState.value = AppLockState.Locked
                    }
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

    override suspend fun isOn(): Boolean =
        screenLock.isSupported && lockSettings.isEnabled().getOrDefault(true)

    override suspend fun setOn(isOn: Boolean): Result<Unit> =
        lockSettings.setEnabled(isOn).onSuccess {
            withContext(mainDispatcher) { this@DefaultAppLock.isOn = isOn }
        }
}
