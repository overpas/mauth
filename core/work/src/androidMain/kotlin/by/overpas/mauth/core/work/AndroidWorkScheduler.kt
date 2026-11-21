package by.overpas.mauth.core.work

import androidx.work.WorkManager
import com.arkivanov.essenty.lifecycle.Lifecycle

internal class AndroidWorkScheduler(
    workManager: WorkManager,
    private val works: Set<BackgroundWork>,
) : WorkScheduler {

    private val queue = AndroidWorkQueue(workManager)

    override suspend fun start(lifecycle: Lifecycle) {
        works.forEach { work -> queue.apply(work.id, work.isOn()) }
        lifecycle.stops().collect {
            works.forEach { work ->
                val isOn = work.isOn()
                queue.apply(work.id, isOn)
                if (isOn) {
                    queue.runInBackground(work.id)
                }
            }
        }
    }
}
