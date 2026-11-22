package by.overpas.mauth.core.sync.backup

import by.overpas.mauth.core.db.SyncSnapshot
import by.overpas.mauth.core.google.DriveApi
import by.overpas.mauth.core.google.DriveFile
import by.overpas.mauth.core.kotlinx.result.flatMap
import dev.zacsweers.metro.Inject

private const val FILE_NAME = "mauth-sync.json"

@Inject
internal class DefaultDriveBackupRepository(
    private val driveApi: DriveApi,
    private val driveBackupMapper: DriveBackupMapper,
) : SyncDriveBackupRepository {

    override suspend fun find(): Result<DriveBackup?> =
        driveApi.find(FILE_NAME).flatMap { file ->
            if (file == null) {
                Result.success(null)
            } else {
                driveApi.download(file.id).flatMap { text -> driveBackupMapper.decode(file, text) }
            }
        }

    override suspend fun save(
        file: DriveFile?,
        snapshot: SyncSnapshot,
    ): Result<DriveFile> {
        val text = driveBackupMapper.encode(snapshot)
        return if (file == null) {
            driveApi.create(
                FILE_NAME,
                text,
            )
        } else {
            driveApi.update(file.id, text)
        }
    }

    override suspend fun version(file: DriveFile): Result<DriveFile> =
        driveApi.version(file.id)

    override suspend fun delete(): Result<Unit> =
        driveApi.find(FILE_NAME).flatMap { file ->
            if (file == null) Result.success(Unit) else driveApi.delete(file.id)
        }
}
