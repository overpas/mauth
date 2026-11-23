package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.db.OtpSyncDb
import by.overpas.mauth.core.db.SyncChanges
import by.overpas.mauth.core.db.SyncSnapshot

internal class FakeOtpSyncDb(
    private val snapshot: SyncSnapshot,
    private val isUnchanged: Boolean = true,
) : OtpSyncDb {

    val applied = mutableListOf<SyncChanges>()

    override suspend fun snapshot(): SyncSnapshot =
        snapshot

    override suspend fun apply(
        base: SyncSnapshot,
        changes: SyncChanges,
    ): Boolean {
        if (isUnchanged) {
            applied.add(changes)
        }
        return isUnchanged
    }
}
