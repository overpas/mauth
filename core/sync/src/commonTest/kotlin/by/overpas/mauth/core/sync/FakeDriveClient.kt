package by.overpas.mauth.core.sync

import by.overpas.mauth.core.google.DriveClient
import by.overpas.mauth.core.google.DriveFile

internal class FakeDriveClient(
    finds: List<Result<DriveFile?>> = emptyList(),
    downloads: List<Result<String>> = emptyList(),
    saves: List<Result<DriveFile>> = emptyList(),
    versions: List<Result<DriveFile>> = emptyList(),
) : DriveClient {

    private val findQueue = ArrayDeque(finds)
    private val downloadQueue = ArrayDeque(downloads)
    private val saveQueue = ArrayDeque(saves)
    private val versionQueue = ArrayDeque(versions)
    private var stored: Pair<DriveFile, String>? = null

    val created = mutableListOf<String>()
    val updated = mutableListOf<String>()
    val deleted = mutableListOf<String>()
    var downloadCount = 0
        private set

    override suspend fun find(name: String): Result<DriveFile?> =
        findQueue.removeFirstOrNull() ?: Result.success(stored?.first)

    override suspend fun download(id: String): Result<String> {
        downloadCount++
        return downloadQueue.removeFirstOrNull() ?: Result.success(checkNotNull(stored).second)
    }

    override suspend fun create(
        name: String,
        content: String,
    ): Result<DriveFile> {
        created.add(content)
        return saveQueue.removeFirst().onSuccess { file -> stored = file to content }
    }

    override suspend fun update(
        id: String,
        content: String,
    ): Result<DriveFile> {
        updated.add(content)
        return saveQueue.removeFirst()
    }

    override suspend fun delete(id: String): Result<Unit> {
        deleted.add(id)
        return Result.success(Unit)
    }

    override suspend fun version(id: String): Result<DriveFile> =
        versionQueue.removeFirst()
}
