package by.overpas.mauth.core.sync.overview

import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.status.SyncStatus
import kotlin.time.Instant

data class SyncOverview(
    val account: GoogleAccount?,
    val status: SyncStatus,
    val readAt: Instant,
)
