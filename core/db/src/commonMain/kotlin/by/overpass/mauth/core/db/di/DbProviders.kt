package by.overpass.mauth.core.db.di

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import by.overpass.mauth.core.arch.di.ComputationDispatcher
import by.overpass.mauth.core.arch.di.IoDispatcher
import by.overpass.mauth.core.db.DriverFactory
import by.overpass.mauth.core.db.OtpDb
import by.overpass.mauth.core.db.OtpEntriesDatabase
import by.overpass.mauth.core.db.OtpEntriesQueries
import by.overpass.mauth.core.db.OtpEntryMapper
import by.overpass.mauth.core.db.SqliteOtpDb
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
    internal fun dbFileName(): String =
        DB_FILE_NAME

    @Provides
    @GraphPrivate
    @SingleIn(AppScope::class)
    internal fun sqlDriver(driverFactory: DriverFactory): SqlDriver =
        driverFactory.create()

    @Provides
    @GraphPrivate
    @SingleIn(AppScope::class)
    internal fun database(sqlDriver: SqlDriver): OtpEntriesDatabase =
        OtpEntriesDatabase(sqlDriver)

    @Provides
    @GraphPrivate
    @SingleIn(AppScope::class)
    internal fun codeEntriesQueries(database: OtpEntriesDatabase): OtpEntriesQueries =
        database.otpEntriesQueries

    @Provides
    @SingleIn(AppScope::class)
    fun codeEntriesDb(
        queries: OtpEntriesQueries,
        mapper: OtpEntryMapper,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
        @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
    ): OtpDb =
        SqliteOtpDb(
            otpEntriesQueries = queries,
            mapper = mapper,
            ioDispatcher = ioDispatcher,
            computationDispatcher = computationDispatcher,
        )
}
