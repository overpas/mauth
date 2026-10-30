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

interface OtpDb {

    fun all(): Flow<List<OtpInfo>>

    suspend fun getAll(): List<OtpInfo>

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

    override suspend fun hasSecret(secret: Secret): Boolean =
        withContext(ioDispatcher) {
            otpEntriesQueries().countOtpEntriesBySecret(secret.bytes()).executeAsOne() > 0L
        }

    override suspend fun insert(otpInfo: OtpInfo): Long =
        withContext(ioDispatcher) {
            with(mapper.map(otpInfo)) {
                otpEntriesQueries().insertOtpEntry(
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
                ).await()
            }
        }

    override suspend fun insertIfNewSecret(info: OtpInfo): Boolean =
        withContext(ioDispatcher) {
            val queries = otpEntriesQueries()
            val entry = mapper.map(info)
            queries.transactionWithResult {
                val isNew = queries.countOtpEntriesBySecret(entry.secret).executeAsOne() == 0L
                if (isNew) {
                    queries.insertOtpEntry(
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
                    )
                }
                isNew
            }
        }

    override suspend fun insertAll(otpInfos: List<OtpInfo>) {
        withContext(ioDispatcher) {
            val queries = otpEntriesQueries()
            queries.transaction {
                otpInfos.map(mapper::map).forEach { entry ->
                    queries.insertOtpEntry(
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
                    )
                }
            }
        }
    }

    override suspend fun update(otpInfo: OtpInfo) {
        withContext(ioDispatcher) {
            with(mapper.map(otpInfo)) {
                otpEntriesQueries().updateOtpEntry(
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
                ).await()
            }
        }
    }

    override suspend fun delete(id: String) {
        withContext(ioDispatcher) {
            otpEntriesQueries().deleteOtpEntryById(id).await()
        }
    }
}
