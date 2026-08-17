package by.overpas.mauth.core.db.di

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.db.DriverFactory
import by.overpas.mauth.core.db.IdGenerator
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.db.OtpEntriesDatabase
import by.overpas.mauth.core.db.OtpEntriesQueries
import by.overpas.mauth.core.db.OtpEntryMapper
import by.overpas.mauth.core.db.SqliteOtpDb
import by.overpas.mauth.core.db.UuidIdGenerator
import by.overpas.mauth.core.db.insertMockEntriesIfEmpty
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
            // TEMPORARY: seeds mock entries on first run, see MockOtpEntries.kt. Seeding here
            // rather than in a coroutine at start-up is deliberate — it runs before anything can
            // read the database, so the first frame already has an entry to show.
//            .also(OtpEntriesQueries::insertMockEntriesIfEmpty)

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

    @Provides
    @SingleIn(AppScope::class)
    fun idGenerator(): IdGenerator =
        UuidIdGenerator()
}
