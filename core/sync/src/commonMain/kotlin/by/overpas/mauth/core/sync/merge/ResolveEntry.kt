package by.overpas.mauth.core.sync.merge

import by.overpas.mauth.core.db.sync.SyncEntry
import by.overpas.mauth.core.otp.HotpConfig

internal fun resolveEntry(
    local: SyncEntry,
    remote: SyncEntry,
): SyncEntry {
    val isRemoteLatest = remote.updatedAt >= local.updatedAt
    val latest = if (isRemoteLatest) remote else local
    val config = latest.info.config
    val earlierConfig = if (isRemoteLatest) local.info.config else remote.info.config
    return if (config is HotpConfig && earlierConfig is HotpConfig) {
        val counter = maxOf(config.counter, earlierConfig.counter)
        latest.copy(info = latest.info.copy(config = config.copy(counter = counter)))
    } else {
        latest
    }
}
