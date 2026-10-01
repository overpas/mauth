package by.overpas.mauth.core.db.di

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlSchema
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.db.DriverFactory
import by.overpas.mauth.core.db.IdGenerator
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.db.OtpEntriesDatabase
import by.overpas.mauth.core.db.OtpEntryMapper
import by.overpas.mauth.core.db.SqliteOtpDb
import by.overpas.mauth.core.db.UuidIdGenerator
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.GraphPrivate
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher

private const val DB_FILE_NAME = "otp_entries.db"

@BindingContainer
@ContributesTo(AppScope::class)
object DbProviders {

    @Provides
    @GraphPrivate
    @SingleIn(AppScope::class)
    internal fun schema(): SqlSchema<QueryResult.Value<Unit>> =
        OtpEntriesDatabase.Schema

    @Provides
    @GraphPrivate
    @SingleIn(AppScope::class)
    internal fun fileName(): String =
        DB_FILE_NAME

    @Provides
    @GraphPrivate
    @SingleIn(AppScope::class)
    internal fun otpEntriesQueriesProvider(
        driverFactory: DriverFactory,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): OtpEntriesQueriesProvider =
        OtpEntriesQueriesProvider(
            driverFactory = driverFactory,
            ioDispatcher = ioDispatcher,
        )

    @Provides
    @SingleIn(AppScope::class)
    internal fun otpEntries(
        queriesProvider: OtpEntriesQueriesProvider,
        mapper: OtpEntryMapper,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
        @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
    ): OtpDb =
        SqliteOtpDb(
            otpEntriesQueries = queriesProvider::get,
            mapper = mapper,
            ioDispatcher = ioDispatcher,
            computationDispatcher = computationDispatcher,
        )

    @Provides
    @SingleIn(AppScope::class)
    fun idGenerator(): IdGenerator =
        UuidIdGenerator()
}
