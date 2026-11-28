package by.overpas.mauth.core.db.sync

import by.overpas.mauth.core.db.OtpEntriesQueries
import by.overpas.mauth.core.db.OtpEntryMapper
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

interface OtpSyncDb {

    suspend fun snapshot(): SyncSnapshot

    suspend fun apply(
        base: SyncSnapshot,
        changes: SyncChanges,
    ): Boolean

    suspend fun forgetRemovals()
}

internal class SqliteOtpSyncDb(
    private val otpEntriesQueries: suspend () -> OtpEntriesQueries,
    private val otpEntryMapper: OtpEntryMapper,
    private val ioDispatcher: CoroutineDispatcher,
) : OtpSyncDb {

    override suspend fun snapshot(): SyncSnapshot =
        withContext(ioDispatcher) {
            val queries = otpEntriesQueries()
            queries.transactionWithResult { queries.readSnapshot() }
        }

    override suspend fun apply(
        base: SyncSnapshot,
        changes: SyncChanges,
    ): Boolean =
        withContext(ioDispatcher) {
            val queries = otpEntriesQueries()
            queries.transactionWithResult {
                val current = queries.readSnapshot()
                val isUnchanged = current.removals.toSet() == base.removals.toSet() &&
                    current.entries.associate { entry -> entry.info.id to entry.updatedAt } ==
                    base.entries.associate { entry -> entry.info.id to entry.updatedAt }
                if (isUnchanged) {
                    queries.write(changes)
                }
                isUnchanged
            }
        }

    override suspend fun forgetRemovals() {
        withContext(ioDispatcher) { otpEntriesQueries().forgetAllRemovedOtpEntries() }
    }

    private fun OtpEntriesQueries.readSnapshot(): SyncSnapshot =
        SyncSnapshot(
            entries = getAllOtpEntries().executeAsList().mapNotNull { entry ->
                otpEntryMapper.map(entry)?.let { info -> SyncEntry(info, entry.updatedAt) }
            },
            removals = getAllRemovedOtpEntries().executeAsList().map { removed ->
                SyncRemoval(removed.id, removed.removedAt)
            },
        )

    private fun OtpEntriesQueries.write(changes: SyncChanges) {
        changes.renames.forEach { (oldId, newId) -> renameOtpEntry(newId, oldId) }
        changes.deleteIds.forEach { id -> deleteOtpEntryById(id) }
        changes.upsert.forEach { synced ->
            with(otpEntryMapper.map(synced.info)) {
                insertOtpEntryIfMissing(
                    id = id,
                    otpType = otpType,
                    name = name,
                    issuer = issuer,
                    note = note,
                    secret = secret,
                    digits = digits,
                    hashingAlgorithm = hashingAlgorithm,
                    counter = counter,
                    period = period,
                    updatedAt = synced.updatedAt,
                )
                updateOtpEntry(
                    otpType = otpType,
                    name = name,
                    issuer = issuer,
                    note = note,
                    secret = secret,
                    digits = digits,
                    hashingAlgorithm = hashingAlgorithm,
                    counter = counter,
                    period = period,
                    id = id,
                )
                setOtpEntryUpdatedAt(synced.updatedAt, id)
                forgetRemovedOtpEntry(id)
            }
        }
        changes.removals.forEach { removal -> recordRemovedOtpEntry(removal.id, removal.removedAt) }
    }
}
