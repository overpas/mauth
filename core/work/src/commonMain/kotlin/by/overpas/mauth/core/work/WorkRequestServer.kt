package by.overpas.mauth.core.work

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch

@Inject
@SingleIn(AppScope::class)
internal class WorkRequestServer(private val backgroundWorks: Set<BackgroundWork>) {

    private val requests = Channel<RunRequest>(Channel.UNLIMITED)

    suspend fun run(id: String): Result<Unit> {
        val request = RunRequest(id = id, result = CompletableDeferred())
        requests.send(request)
        return request.result.await()
    }

    suspend fun serve(onRun: (Job) -> Unit = {}) {
        coroutineScope {
            for ((id, result) in requests) {
                val job = launch { result.complete(runWork(id)) }
                onRun(job)
            }
        }
    }

    private suspend fun runWork(id: String): Result<Unit> =
        backgroundWorks.firstOrNull { work -> work.id == id }?.run()
            ?: Result.failure(IllegalArgumentException("No background work $id"))
}
