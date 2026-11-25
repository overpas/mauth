package by.overpas.mauth.feature.sync.settings

import by.overpas.mauth.core.sync.error.SyncError
import by.overpas.mauth.core.sync.overview.SyncOverview

internal fun SyncOverview.isSignInOffered(): Boolean =
    account == null || status.error == SyncError.NoAccess
