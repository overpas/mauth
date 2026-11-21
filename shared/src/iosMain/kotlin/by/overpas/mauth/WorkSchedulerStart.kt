package by.overpas.mauth

import by.overpas.mauth.core.work.WorkScheduler
import com.arkivanov.essenty.lifecycle.Lifecycle
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

fun startWorkScheduler(
    scheduler: WorkScheduler,
    dispatcher: CoroutineDispatcher,
    lifecycle: Lifecycle,
) {
    val workScope = CoroutineScope(dispatcher)
    workScope.launch(start = CoroutineStart.UNDISPATCHED) { scheduler.start(lifecycle) }
}
