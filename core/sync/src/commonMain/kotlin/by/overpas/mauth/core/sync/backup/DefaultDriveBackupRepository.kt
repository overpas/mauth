package by.overpas.mauth.core.sync.backup

import by.overpas.mauth.core.db.sync.SyncSnapshot
import by.overpas.mauth.core.google.drive.DriveApi
import by.overpas.mauth.core.google.drive.DriveFile
import by.overpas.mauth.core.google.error.GoogleException
import by.overpas.mauth.core.kotlinx.result.flatMap
import dev.zacsweers.metro.Inject

private const val FILE_NAME = "mauth-sync.json"

@Inject
internal class DefaultDriveBackupRepository(
    private val driveApi: DriveApi,
    private val driveBackupCodec: DriveBackupCodec,
) : DriveBackupRepository {

    override suspend fun find(): Result<DriveBackup?> =
        driveApi.find(FILE_NAME).flatMap { files ->
            val file = files.firstOrNull()
            if (file == null) {
                Result.success(null)
            } else {
                driveApi.download(file.id)
                    .flatMap { text -> driveBackupCodec.decode(text) }
                    .map { snapshot -> DriveBackup(file = file, snapshot = snapshot) }
                    .orIfNotFound(null)
            }
        }

    override suspend fun save(
        file: DriveFile?,
        snapshot: SyncSnapshot,
    ): Result<DriveFile> {
        val text = driveBackupCodec.encode(snapshot)
        return if (file == null) {
            driveApi.create(
                FILE_NAME,
                text,
            )
        } else {
            driveApi.update(file.id, text)
        }
    }

    override suspend fun refresh(file: DriveFile): Result<DriveFile> =
        driveApi.get(file.id)

    override suspend fun delete(): Result<Unit> =
        driveApi.find(FILE_NAME).flatMap { files ->
            files.fold(Result.success(Unit)) { result, file ->
                result.flatMap { driveApi.delete(file.id).orIfNotFound(Unit) }
            }
        }

    private fun <T> Result<T>.orIfNotFound(value: T): Result<T> =
        if (exceptionOrNull() is GoogleException.NotFound) Result.success(value) else this
}
