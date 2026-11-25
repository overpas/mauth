package by.overpas.mauth.core.sync.merge

import by.overpas.mauth.core.db.sync.SyncEntry

internal fun adoptRemoteIds(
    local: List<SyncEntry>,
    remote: List<SyncEntry>,
): IdAdoption {
    val remoteBySecret = remote.associateBy { it.info.config.secret }
    val remoteIds = remote.map { it.info.id }.toSet()
    val localIds = local.map { it.info.id }.toSet()
    val adopted = linkedMapOf<String, String>()
    val entries = local.map { entry ->
        val match = remoteBySecret[entry.info.config.secret]
        val isAdoptable = match != null &&
            entry.info.id !in remoteIds &&
            match.info.id !in localIds &&
            match.info.id !in adopted.values
        if (match != null && isAdoptable) {
            adopted[entry.info.id] = match.info.id
            entry.copy(info = entry.info.copy(id = match.info.id))
        } else {
            entry
        }
    }
    return IdAdoption(
        entries = entries,
        renames = adopted,
    )
}
