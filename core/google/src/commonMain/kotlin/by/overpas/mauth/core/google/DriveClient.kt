package by.overpas.mauth.core.google

interface DriveClient {

    suspend fun find(name: String): Result<DriveFile?>

    suspend fun download(id: String): Result<String>

    suspend fun create(
        name: String,
        content: String,
    ): Result<DriveFile>

    suspend fun update(
        id: String,
        content: String,
    ): Result<DriveFile>

    suspend fun delete(id: String): Result<Unit>

    suspend fun version(id: String): Result<DriveFile>
}
