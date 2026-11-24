package by.overpas.mauth.core.sync.overview

interface SyncOverviewReader {

    suspend fun read(): SyncOverview
}
