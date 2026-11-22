package by.overpas.mauth.core.sync.backup

interface DriveBackupRepository {

    suspend fun delete(): Result<Unit>
}
