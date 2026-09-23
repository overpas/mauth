package by.overpas.mauth.core.db

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.otp.OtpInfo
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

interface OtpDb {

    fun all(): Flow<List<OtpInfo>>

    suspend fun getAll(): List<OtpInfo>

    suspend fun insert(otpInfo: OtpInfo): Long
}

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
class SqliteOtpDb(
    private val otpEntriesQueries: OtpEntriesQueries,
    private val mapper: OtpEntryMapper,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher,
    @ComputationDispatcher private val computationDispatcher: CoroutineDispatcher,
) : OtpDb {

    override fun all(): Flow<List<OtpInfo>> = otpEntriesQueries.getAllOtpEntries()
        .asFlow()
        .mapToList(ioDispatcher)
        .map { list -> list.mapNotNull(mapper::map) }
        .flowOn(computationDispatcher)

    override suspend fun getAll(): List<OtpInfo> = withContext(ioDispatcher) {
        otpEntriesQueries.getAllOtpEntries()
            .executeAsList()
            .mapNotNull(mapper::map)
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
