package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.db.sync.OtpSyncDb
import by.overpas.mauth.core.db.sync.SyncChanges
import by.overpas.mauth.core.db.sync.SyncSnapshot

internal class FakeOtpSyncDb(
    private val snapshot: SyncSnapshot = SyncSnapshot(emptyList(), emptyList()),
    var isUnchanged: Boolean = true,
) : OtpSyncDb {

    val applied = mutableListOf<SyncChanges>()

    var isForgetRemovalsCalled = false
        private set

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

    override suspend fun forgetRemovals() {
        isForgetRemovalsCalled = true
    }
}
