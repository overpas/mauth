package by.overpas.mauth.core.sync.run

interface SyncRunner {

    suspend fun run(): Result<Unit>
}
