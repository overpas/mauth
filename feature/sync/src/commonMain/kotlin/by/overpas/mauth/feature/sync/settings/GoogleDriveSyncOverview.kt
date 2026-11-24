package by.overpas.mauth.feature.sync.settings

import by.overpas.mauth.core.google.account.GoogleAccount
import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.feature.sync.LastSync

internal data class GoogleDriveSyncOverview(
    val account: GoogleAccount?,
    val lastSync: LastSync?,
    val error: SyncError?,
)
