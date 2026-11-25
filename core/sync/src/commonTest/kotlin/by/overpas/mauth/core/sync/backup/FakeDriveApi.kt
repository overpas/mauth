package by.overpas.mauth.core.sync.backup

import by.overpas.mauth.core.google.drive.DriveApi
import by.overpas.mauth.core.google.drive.DriveFile

internal class FakeDriveApi(
    finds: List<Result<List<DriveFile>>> = emptyList(),
    downloads: List<Result<String>> = emptyList(),
    saves: List<Result<DriveFile>> = emptyList(),
    revisions: List<Result<DriveFile>> = emptyList(),
    deletions: List<Result<Unit>> = emptyList(),
) : DriveApi {

    private val findQueue = ArrayDeque(finds)
    private val downloadQueue = ArrayDeque(downloads)
    private val saveQueue = ArrayDeque(saves)
    private val revisionQueue = ArrayDeque(revisions)
    private val deletionQueue = ArrayDeque(deletions)
    private var stored: Pair<DriveFile, String>? = null

    val created = mutableListOf<String>()
    val updated = mutableListOf<String>()
    val deleted = mutableListOf<String>()
    var downloadCount = 0
        private set

    override suspend fun find(name: String): Result<List<DriveFile>> =
        findQueue.removeFirstOrNull() ?: Result.success(listOfNotNull(stored?.first))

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
        return deletionQueue.removeFirstOrNull() ?: Result.success(Unit)
    }

    override suspend fun get(id: String): Result<DriveFile> =
        revisionQueue.removeFirst()
}
