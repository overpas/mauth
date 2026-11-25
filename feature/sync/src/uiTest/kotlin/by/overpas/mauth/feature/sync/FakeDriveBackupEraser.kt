package by.overpas.mauth.feature.sync

import by.overpas.mauth.core.sync.backup.DriveBackupEraser

class FakeDriveBackupEraser(
    private val sync: FakeSync,
    private val outcome: Result<Unit> = Result.success(Unit),
) : DriveBackupEraser {

    var deleteCount = 0
        private set

    override suspend fun deleteAndTurnOff(): Result<Unit> {
        deleteCount++
        return outcome.onSuccess { sync.turnOff() }
    }
}
