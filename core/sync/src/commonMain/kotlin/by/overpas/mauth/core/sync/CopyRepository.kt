package by.overpas.mauth.core.sync

import by.overpas.mauth.core.db.SyncRemoval
import by.overpas.mauth.core.db.SyncSnapshot
import by.overpas.mauth.core.google.DriveApi
import by.overpas.mauth.core.google.DriveFile
import by.overpas.mauth.core.kotlinx.result.flatMap
import by.overpas.mauth.core.serialization.JsonCodec
import by.overpas.mauth.core.serialization.decode
import by.overpas.mauth.core.serialization.encode
import dev.zacsweers.metro.Inject

private const val FILE_NAME = "mauth-sync.json"
private const val FORMAT_VERSION = 1

@Inject
internal class CopyRepository(
    private val drive: DriveApi,
    private val codec: JsonCodec,
    private val mapper: CopyMapper,
) {

    suspend fun find(): Result<RemoteCopy?> =
        drive.find(FILE_NAME).flatMap { file ->
            if (file == null) {
                Result.success(null)
            } else {
                drive.download(file.id).flatMap { text -> parse(file, text) }
            }
        }

    suspend fun save(
        file: DriveFile?,
        snapshot: SyncSnapshot,
    ): Result<DriveFile> {
        val copy = SyncCopy(
            formatVersion = FORMAT_VERSION,
            accounts = snapshot.entries.map { entry -> mapper.map(entry) },
            removed = snapshot.removals.map { CopyRemoval(it.id, it.removedAt) },
        )
        val text = codec.encode(copy)
        return if (file == null) drive.create(FILE_NAME, text) else drive.update(file.id, text)
    }

    suspend fun version(file: DriveFile): Result<DriveFile> =
        drive.version(file.id)

    suspend fun delete(): Result<Unit> =
        drive.find(FILE_NAME).flatMap { file ->
            if (file == null) Result.success(Unit) else drive.delete(file.id)
        }

    private fun parse(
        file: DriveFile,
        text: String,
    ): Result<RemoteCopy?> =
        codec.decode<CopyVersion>(text).flatMap { version ->
            if (version.formatVersion > FORMAT_VERSION) {
                Result.failure(SyncFailure(SyncError.NewerVersion))
            } else {
                codec.decode<SyncCopy>(text).map { copy ->
                    RemoteCopy(
                        file = file,
                        snapshot = SyncSnapshot(
                            entries = copy.accounts.mapNotNull { account -> mapper.map(account) },
                            removals = copy.removed.map { SyncRemoval(it.id, it.removedAt) },
                        ),
                    )
                }
            }
        }
}
