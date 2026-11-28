package by.overpas.mauth.core.sync.work

interface SyncRequester {

    suspend fun runNow(): Result<Unit>
}
