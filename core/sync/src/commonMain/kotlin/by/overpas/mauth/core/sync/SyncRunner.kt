package by.overpas.mauth.core.sync

interface SyncRunner {

    suspend fun run(): Result<Unit>
}
