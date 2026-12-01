package by.overpas.mauth.core.lock

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.mauth.core.lock.screen.ScreenLock
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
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
) : AppLock,
    AppLockLifecycleCallbacks {

    private val mutableState = MutableStateFlow(
        if (screenLock.isSupported) AppLockState.Checking else AppLockState.Unlocked,
    )

    private var isOnForRelock = true

    private var stoppedAt: Instant? = null

    override val state: StateFlow<AppLockState> =
        mutableState

    override suspend fun onAppLaunch() {
        val isOnAtLaunch = isOn()
        withContext(mainDispatcher) {
            isOnForRelock = isOnAtLaunch
            mutableState.value = if (isOnForRelock) AppLockState.Locked else AppLockState.Unlocked
        }
    }

    override fun onAppStop() {
        stoppedAt = currentTime()
    }

    override fun onAppStart() {
        val stopped = stoppedAt ?: return
        stoppedAt = null
        val now = currentTime()
        if (isOnForRelock && (now < stopped || now - stopped >= RELOCK_AFTER)) {
            mutableState.value = AppLockState.Locked
        }
    }

    override fun unlock() {
        mutableState.value = AppLockState.Unlocked
    }

    override suspend fun isOn(): Boolean =
        screenLock.isSupported && lockSettings.isOn().getOrDefault(true)

    override suspend fun setOn(isOn: Boolean): Result<Unit> =
        lockSettings.setOn(isOn).onSuccess {
            withContext(mainDispatcher) { isOnForRelock = isOn }
        }
}
