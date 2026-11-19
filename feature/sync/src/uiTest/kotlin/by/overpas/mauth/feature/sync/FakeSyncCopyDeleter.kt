package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.sync.SyncCopyDeleter

class FakeSyncCopyDeleter(private val outcome: Result<Unit> = Result.success(Unit)) :
    SyncCopyDeleter {

    var deleteCount = 0
        private set

    override suspend fun delete(): Result<Unit> {
        deleteCount++
        return outcome
    }
}
