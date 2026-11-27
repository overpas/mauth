package by.overpas.mauth

import by.overpas.mauth.core.lock.AppLock
import by.overpas.mauth.core.work.WorkScheduler
import com.arkivanov.essenty.lifecycle.Lifecycle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

fun startAppServices(
    scope: CoroutineScope,
    workScheduler: WorkScheduler,
    appLock: AppLock,
    lifecycle: Lifecycle,
) {
    scope.launch(start = CoroutineStart.UNDISPATCHED) { workScheduler.runWith(lifecycle) }
    scope.launch(start = CoroutineStart.UNDISPATCHED) { appLock.runWith(lifecycle) }
}
