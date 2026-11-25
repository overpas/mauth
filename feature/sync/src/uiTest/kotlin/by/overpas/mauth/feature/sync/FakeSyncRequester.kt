package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.sync.work.SyncRequester

class FakeSyncRequester(private val sync: suspend () -> Unit = {}) : SyncRequester {

    var runCount = 0
        private set

    override suspend fun runNow(): Result<Unit> {
        runCount++
        sync()
        return Result.success(Unit)
    }
}
