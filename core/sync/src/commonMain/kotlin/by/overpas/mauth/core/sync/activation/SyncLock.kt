package by.overpas.mauth.core.sync.activation

import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

@Inject
@SingleIn(AppScope::class)
internal class SyncLock {

    private val mutex = Mutex()

    suspend fun <T> withLock(action: suspend () -> T): T =
        mutex.withLock { action() }
}
