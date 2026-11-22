package by.overpas.mauth.core.sync.run

import by.overpas.mauth.core.db.OtpSyncDb
import by.overpas.mauth.core.db.SyncChanges
import by.overpas.mauth.core.db.SyncSnapshot

internal class FakeOtpSyncDb(private val current: SyncSnapshot) : OtpSyncDb {

    val applied = mutableListOf<SyncChanges>()

    override suspend fun snapshot(): SyncSnapshot =
        current

    override suspend fun apply(changes: SyncChanges) {
        applied.add(changes)
    }
}
