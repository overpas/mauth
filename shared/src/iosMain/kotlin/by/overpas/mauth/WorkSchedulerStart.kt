package by.overpas.mauth

import by.overpas.mauth.core.work.WorkScheduler
import com.arkivanov.essenty.lifecycle.Lifecycle
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

fun startWorkScheduler(
    workScope: CoroutineScope,
    workScheduler: WorkScheduler,
    lifecycle: Lifecycle,
) {
    workScope.launch(start = CoroutineStart.UNDISPATCHED) { workScheduler.runWith(lifecycle) }
}
