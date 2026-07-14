package by.overpass.mauth.core.db

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

interface OtpEntriesDb {

    fun all(): Flow<List<OtpEntryModel>>

    suspend fun getAll(): List<OtpEntryModel>

    suspend fun insert(entry: OtpEntryModel): Long
}

@ContributesBinding(AppScope::class)
internal class SqliteOtpEntriesDb(
    private val otpEntriesQueries: OtpEntriesQueries,
) : OtpEntriesDb {

    override fun all(): Flow<List<OtpEntryModel>> =
        otpEntriesQueries.getAllOtpEntries()
            .asFlow()
            .mapToList(Dispatchers.IO)
            .map { list -> list.map(OtpEntry::toModel) }
            .flowOn(Dispatchers.Default)

    override suspend fun getAll(): List<OtpEntryModel> = withContext(Dispatchers.IO) {
        otpEntriesQueries.getAllOtpEntries()
            .executeAsList()
            .map(OtpEntry::toModel)
    }

    override suspend fun insert(entry: OtpEntryModel): Long = withContext(Dispatchers.IO) {
        with(entry) {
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
                pin = pin,
                usageCount = usageCount,
            ).await()
        }
    }
}
