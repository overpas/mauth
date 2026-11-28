package by.overpas.mauth.core.sync.activation

import by.overpas.mauth.core.sync.backup.DriveBackupEraser
import by.overpas.mauth.core.sync.backup.DriveBackupRepository
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.withContext

@Inject
internal class DefaultDriveBackupEraser(
    private val driveBackupRepository: DriveBackupRepository,
    private val syncSwitch: SyncSwitch,
    private val syncLock: SyncLock,
) : DriveBackupEraser {

    override suspend fun deleteAndTurnOff(): Result<Unit> =
        syncLock.withLock {
            withContext(NonCancellable) {
                driveBackupRepository.delete().onSuccess { syncSwitch.turnOff() }
            }
        }
}
