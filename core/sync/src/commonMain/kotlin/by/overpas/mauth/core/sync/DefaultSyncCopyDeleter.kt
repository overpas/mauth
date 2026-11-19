package by.overpas.mauth.core.sync

internal class DefaultSyncCopyDeleter(private val copies: CopyRepository) : SyncCopyDeleter {

    override suspend fun delete(): Result<Unit> =
        copies.delete()
}
