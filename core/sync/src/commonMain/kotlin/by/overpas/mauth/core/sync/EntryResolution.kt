package by.overpas.mauth.core.sync

import by.overpas.mauth.core.db.SyncEntry

internal sealed interface EntryResolution {

    data class Kept(val entry: SyncEntry) : EntryResolution

    data class Removed(val removedAt: Long) : EntryResolution
}
