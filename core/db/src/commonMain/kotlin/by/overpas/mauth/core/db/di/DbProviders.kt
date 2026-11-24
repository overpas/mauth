package by.overpas.mauth.core.db.di

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlSchema
import by.overpas.mauth.core.arch.di.ComputationDispatcher
import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.mauth.core.db.IdGenerator
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.db.OtpEntriesDatabase
import by.overpas.mauth.core.db.OtpEntryMapper
import by.overpas.mauth.core.db.SqliteOtpDb
import by.overpas.mauth.core.db.UuidIdGenerator
import by.overpas.mauth.core.db.sync.OtpSyncDb
import by.overpas.mauth.core.db.sync.SqliteOtpSyncDb
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.GraphPrivate
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher
import kotlin.time.Instant

private const val DB_FILE_NAME = "otp_entries.db"

@BindingContainer
@ContributesTo(AppScope::class)
abstract class DbProviders {

    @Binds
    internal abstract val UuidIdGenerator.bind: IdGenerator

    companion object {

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
        @SingleIn(AppScope::class)
        internal fun otpEntries(
            queriesProvider: OtpEntriesQueriesProvider,
            mapper: OtpEntryMapper,
            @IoDispatcher ioDispatcher: CoroutineDispatcher,
            @ComputationDispatcher computationDispatcher: CoroutineDispatcher,
            currentTime: () -> Instant,
        ): OtpDb =
            SqliteOtpDb(
                otpEntriesQueries = queriesProvider::get,
                mapper = mapper,
                ioDispatcher = ioDispatcher,
                computationDispatcher = computationDispatcher,
                currentTime = currentTime,
            )

        @Provides
        @SingleIn(AppScope::class)
        internal fun otpSync(
            otpEntriesQueriesProvider: OtpEntriesQueriesProvider,
            otpEntryMapper: OtpEntryMapper,
            @IoDispatcher ioDispatcher: CoroutineDispatcher,
        ): OtpSyncDb =
            SqliteOtpSyncDb(
                otpEntriesQueries = otpEntriesQueriesProvider::get,
                otpEntryMapper = otpEntryMapper,
                ioDispatcher = ioDispatcher,
            )
    }
}
