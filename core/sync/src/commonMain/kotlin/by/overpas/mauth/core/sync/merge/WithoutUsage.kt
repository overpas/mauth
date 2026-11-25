package by.overpas.mauth.core.sync.merge

import by.overpas.mauth.core.db.sync.SyncEntry

internal fun SyncEntry.withoutUsage(): SyncEntry =
    copy(info = info.copy(usageCount = 0L))
