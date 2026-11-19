package by.overpas.mauth.core.sync

interface SyncCopyDeleter {

    suspend fun delete(): Result<Unit>
}
