package by.overpas.mauth.core.sync.merge

import by.overpas.mauth.core.db.sync.SyncChanges
import by.overpas.mauth.core.db.sync.SyncSnapshot

internal data class MergeResult(
    val base: SyncSnapshot,
    val merged: SyncSnapshot,
    val changes: SyncChanges,
    val isUploadNeeded: Boolean,
)
