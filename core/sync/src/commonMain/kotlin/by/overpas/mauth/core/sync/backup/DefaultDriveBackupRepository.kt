package by.overpas.mauth.core.sync.backup

import by.overpas.mauth.core.db.sync.SyncSnapshot
import by.overpas.mauth.core.google.drive.DriveApi
import by.overpas.mauth.core.google.drive.DriveFile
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
    ): Result<SaveOutcome> {
        val text = driveBackupCodec.encode(snapshot)
        return if (file == null) create(text) else replace(file, text)
    }

    override suspend fun delete(): Result<Unit> =
        driveApi.find(FILE_NAME).flatMap { files ->
            files.fold(Result.success(Unit)) { result, file ->
                result.flatMap { driveApi.delete(file.id).orIfNotFound(Unit) }
            }
        }

    private suspend fun create(text: String): Result<SaveOutcome> =
        driveApi.create(FILE_NAME, text).flatMap { created ->
            driveApi.find(FILE_NAME).flatMap { files ->
                val oldest = files.firstOrNull()
                if (oldest == null || oldest.id == created.id) {
                    verify(created)
                } else {
                    driveApi.delete(created.id)
                        .orIfNotFound(Unit)
                        .map { SaveOutcome.ChangedElsewhere }
                }
            }
        }

    private suspend fun replace(
        file: DriveFile,
        text: String,
    ): Result<SaveOutcome> =
        verify(file).flatMap { outcome ->
            when (outcome) {
                SaveOutcome.Saved -> driveApi.update(file.id, text).flatMap { verify(it) }
                SaveOutcome.ChangedElsewhere -> Result.success(outcome)
            }
        }

    private suspend fun verify(file: DriveFile): Result<SaveOutcome> =
        driveApi.get(file.id).map { current ->
            if (file.revision != null && file.revision == current.revision) {
                SaveOutcome.Saved
            } else {
                SaveOutcome.ChangedElsewhere
            }
        }
}
