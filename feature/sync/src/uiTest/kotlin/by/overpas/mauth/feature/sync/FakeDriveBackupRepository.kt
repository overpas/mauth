package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.sync.backup.DriveBackupRepository

class FakeDriveBackupRepository(private val outcome: Result<Unit> = Result.success(Unit)) :
    DriveBackupRepository {

    var deleteCount = 0
        private set

    override suspend fun delete(): Result<Unit> {
        deleteCount++
        return outcome
    }
}
