package by.overpas.mauth.core.sync

import by.overpas.mauth.core.db.SyncEntry

internal fun adoptRemoteIds(
    local: List<SyncEntry>,
    remote: List<SyncEntry>,
): IdAdoption {
    val remoteBySecret = remote.associateBy { it.info.config.secret }
    val localIds = local.map { it.info.id }.toSet()
    val adopted = linkedMapOf<String, String>()
    val entries = local.map { entry ->
        val match = remoteBySecret[entry.info.config.secret]
        val isAdoptable = match != null &&
            match.info.id != entry.info.id &&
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
        adoptedIds = adopted.values.toSet(),
        replacedIds = adopted.keys.toList(),
    )
}
