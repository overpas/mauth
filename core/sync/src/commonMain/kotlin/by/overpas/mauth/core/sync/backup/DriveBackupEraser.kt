package by.overpas.mauth.core.sync.backup

interface DriveBackupEraser {

    suspend fun delete(): Result<Unit>
}
