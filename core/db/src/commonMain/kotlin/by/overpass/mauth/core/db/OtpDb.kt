package by.overpass.mauth.core.db

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import by.overpass.mauth.core.arch.di.ComputationDispatcher
import by.overpass.mauth.core.otp.OtpInfo
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

interface OtpDb {

    fun all(): Flow<List<OtpInfo>>

    suspend fun getAll(): List<OtpInfo>

    suspend fun insert(otpInfo: OtpInfo): Long
}

internal class SqliteOtpDb(
    private val otpEntriesQueries: OtpEntriesQueries,
    private val mapper: OtpEntryMapper,
    private val ioDispatcher: CoroutineDispatcher,
    private val computationDispatcher: CoroutineDispatcher,
) : OtpDb {

    override fun all(): Flow<List<OtpInfo>> =
        otpEntriesQueries.getAllOtpEntries()
            .asFlow()
            .mapToList(ioDispatcher)
            .map { list -> list.map(mapper::map) }
            .flowOn(computationDispatcher)

    override suspend fun getAll(): List<OtpInfo> = withContext(ioDispatcher) {
        otpEntriesQueries.getAllOtpEntries()
            .executeAsList()
            .map(mapper::map)
    }

    override suspend fun insert(otpInfo: OtpInfo): Long = withContext(ioDispatcher) {
        with(mapper.map(otpInfo)) {
            otpEntriesQueries.insertOtpEntry(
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
}
