package by.overpas.mauth.core.sync.merge

import by.overpas.mauth.core.db.SyncChanges
import by.overpas.mauth.core.db.SyncSnapshot

internal data class MergeResult(
    val base: SyncSnapshot,
    val merged: SyncSnapshot,
    val changes: SyncChanges,
    val isUploadNeeded: Boolean,
)
