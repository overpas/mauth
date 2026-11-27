package by.overpas.mauth

import by.overpas.mauth.core.lock.AppLock
import com.arkivanov.essenty.lifecycle.Lifecycle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

fun startAppLock(
    lockScope: CoroutineScope,
    appLock: AppLock,
    lifecycle: Lifecycle,
) {
    lockScope.launch(start = CoroutineStart.UNDISPATCHED) { appLock.runWith(lifecycle) }
}
