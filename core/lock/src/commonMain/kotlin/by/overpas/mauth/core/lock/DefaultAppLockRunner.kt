package by.overpas.mauth.core.lock

import by.overpas.mauth.core.arch.di.MainDispatcher
import com.arkivanov.essenty.lifecycle.Lifecycle
import com.arkivanov.essenty.lifecycle.subscribe
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext

@Inject
internal class DefaultAppLockRunner(
    private val appLockEvents: AppLockEvents,
    @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
) : AppLockRunner {

    override suspend fun runWith(lifecycle: Lifecycle) {
        appLockEvents.start()
        withContext(mainDispatcher) {
            suspendCancellableCoroutine<Unit> { continuation ->
                val callbacks = lifecycle.subscribe(
                    onStart = appLockEvents::onAppStart,
                    onStop = appLockEvents::onAppStop,
                )
                continuation.invokeOnCancellation { lifecycle.unsubscribe(callbacks) }
            }
        }
    }
}
