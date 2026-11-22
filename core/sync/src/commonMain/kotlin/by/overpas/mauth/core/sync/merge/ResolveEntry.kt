package by.overpas.mauth.core.sync.merge

import by.overpas.mauth.core.db.SyncEntry
import by.overpas.mauth.core.otp.HotpConfig

internal fun resolveEntry(
    candidates: List<SyncEntry>,
    removedAt: Long?,
): EntryResolution {
    val latest = candidates.maxByOrNull { it.updatedAt }
    return if (latest == null || (removedAt != null && removedAt > latest.updatedAt)) {
        EntryResolution.Removed(removedAt ?: 0L)
    } else {
        EntryResolution.Kept(latest.withHighestCounter(candidates))
    }
}

private fun SyncEntry.withHighestCounter(candidates: List<SyncEntry>): SyncEntry {
    val config = info.config
    return if (config is HotpConfig) {
        val counters = candidates.map { candidate ->
            (candidate.info.config as? HotpConfig)?.counter ?: config.counter
        }
        copy(info = info.copy(config = config.copy(counter = counters.max())))
    } else {
        this
    }
}
