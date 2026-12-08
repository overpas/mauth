package by.overpas.mauth.core.db

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import by.overpas.mauth.core.otp.OtpInfo
import by.overpas.mauth.core.otp.Secret
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import kotlin.time.Instant

interface OtpDb {

    fun all(): Flow<List<OtpInfo>>

    suspend fun getAll(): List<OtpInfo>

    suspend fun get(id: String): OtpInfo?

    suspend fun hasSecret(secret: Secret): Boolean

    suspend fun insert(otpInfo: OtpInfo): Long

    suspend fun insertIfNewSecret(info: OtpInfo): Boolean

    suspend fun insertAll(otpInfos: List<OtpInfo>)

    suspend fun update(otpInfo: OtpInfo)

    suspend fun delete(id: String)
}

internal class SqliteOtpDb(
    private val otpEntriesQueries: suspend () -> OtpEntriesQueries,
    private val mapper: OtpEntryMapper,
    private val ioDispatcher: CoroutineDispatcher,
    private val computationDispatcher: CoroutineDispatcher,
    private val currentTime: () -> Instant,
) : OtpDb {

    override fun all(): Flow<List<OtpInfo>> =
        flow { emitAll(otpEntriesQueries().getAllOtpEntries().asFlow()) }
            .mapToList(ioDispatcher)
            .map { list -> list.mapNotNull(mapper::map) }
            .flowOn(computationDispatcher)

    override suspend fun getAll(): List<OtpInfo> =
        withContext(ioDispatcher) {
            otpEntriesQueries().getAllOtpEntries()
                .executeAsList()
                .mapNotNull(mapper::map)
        }

    override suspend fun get(id: String): OtpInfo? =
        withContext(ioDispatcher) {
            otpEntriesQueries().getOtpEntryById(id)
                .executeAsOneOrNull()
                ?.let(mapper::map)
        }

    override suspend fun hasSecret(secret: Secret): Boolean =
        withContext(ioDispatcher) {
            otpEntriesQueries().countOtpEntriesBySecret(secret.bytes()).executeAsOne() > 0L
        }

    override suspend fun insert(otpInfo: OtpInfo): Long =
        inTransaction { insertTouched(mapper.map(otpInfo)) }

    override suspend fun insertIfNewSecret(info: OtpInfo): Boolean =
        inTransaction {
            with(mapper.map(info)) {
                val isInserted = insertOtpEntryIfNewSecret(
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
                    usageCount = usageCount,
                    secret_ = secret,
                ).value > 0L
                if (isInserted) {
                    touch(id)
                }
                isInserted
            }
        }

    override suspend fun insertAll(otpInfos: List<OtpInfo>) {
        inTransaction {
            otpInfos.map(mapper::map).forEach { entry -> insertTouched(entry) }
        }
    }

    override suspend fun update(otpInfo: OtpInfo) {
        inTransaction {
            with(mapper.map(otpInfo)) {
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
                touch(id)
            }
        }
    }

    override suspend fun delete(id: String) {
        inTransaction {
            deleteOtpEntryById(id)
            recordRemovedOtpEntry(id, currentTime().toEpochMilliseconds())
        }
    }

    private suspend fun <T> inTransaction(block: OtpEntriesQueries.() -> T): T =
        withContext(ioDispatcher) {
            val queries = otpEntriesQueries()
            queries.transactionWithResult { queries.block() }
        }

    private fun OtpEntriesQueries.insertTouched(entry: OtpEntry): Long {
        val inserted = insertOtpEntry(
            id = entry.id,
            otpType = entry.otpType,
            name = entry.name,
            issuer = entry.issuer,
            note = entry.note,
            secret = entry.secret,
            digits = entry.digits,
            hashingAlgorithm = entry.hashingAlgorithm,
            counter = entry.counter,
            period = entry.period,
            usageCount = entry.usageCount,
        ).value
        touch(entry.id)
        return inserted
    }

    private fun OtpEntriesQueries.touch(id: String) {
        setOtpEntryUpdatedAt(currentTime().toEpochMilliseconds(), id)
    }
}
