package by.overpas.mauth.core.db

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext

interface OtpSyncDb {

    suspend fun snapshot(): SyncSnapshot

    suspend fun apply(changes: SyncChanges)
}

internal class SqliteOtpSyncDb(
    private val otpEntriesQueries: suspend () -> OtpEntriesQueries,
    private val otpEntryMapper: OtpEntryMapper,
    private val ioDispatcher: CoroutineDispatcher,
) : OtpSyncDb {

    override suspend fun snapshot(): SyncSnapshot =
        withContext(ioDispatcher) {
            val queries = otpEntriesQueries()
            queries.transactionWithResult {
                SyncSnapshot(
                    entries = queries.getAllOtpEntries().executeAsList().mapNotNull { entry ->
                        otpEntryMapper.map(entry)?.let { info -> SyncEntry(info, entry.updatedAt) }
                    },
                    removals = queries.getAllRemovedOtpEntries().executeAsList().map { removed ->
                        SyncRemoval(removed.id, removed.removedAt)
                    },
                )
            }
        }

    override suspend fun apply(changes: SyncChanges) {
        withContext(ioDispatcher) {
            val queries = otpEntriesQueries()
            queries.transaction {
                changes.renames.forEach { (oldId, newId) -> queries.renameOtpEntry(newId, oldId) }
                changes.deleteIds.forEach { id -> queries.deleteOtpEntryById(id) }
                changes.upsert.forEach { synced ->
                    with(otpEntryMapper.map(synced.info)) {
                        queries.insertOtpEntryIfMissing(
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
                        queries.updateOtpEntry(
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
                        queries.setOtpEntryUpdatedAt(synced.updatedAt, id)
                        queries.forgetRemovedOtpEntry(id)
                    }
                }
                changes.removals.forEach { removal ->
                    queries.recordRemovedOtpEntry(removal.id, removal.removedAt)
                }
            }
        }
    }
}
