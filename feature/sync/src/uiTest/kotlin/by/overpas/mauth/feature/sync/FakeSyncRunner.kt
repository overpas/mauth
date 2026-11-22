package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.sync.run.SyncRunner

class FakeSyncRunner(private val sync: suspend () -> Unit = {}) : SyncRunner {

    var runCount = 0
        private set

    override suspend fun run(): Result<Unit> {
        runCount++
        sync()
        return Result.success(Unit)
    }
}
