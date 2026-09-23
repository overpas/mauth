package by.overpas.mauth.core.db.di

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import by.overpas.mauth.core.db.DriverFactory
import by.overpas.mauth.core.db.IdGenerator
import by.overpas.mauth.core.db.OtpEntriesDatabase
import by.overpas.mauth.core.db.OtpEntriesQueries
import by.overpas.mauth.core.db.UuidIdGenerator
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.GraphPrivate
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn

private const val DB_FILE_NAME = "otp_entries.db"

@BindingContainer
@ContributesTo(AppScope::class)
object DbProviders {

    @Provides
    @GraphPrivate
    @SingleIn(AppScope::class)
    internal fun schema(): SqlSchema<QueryResult.Value<Unit>> = OtpEntriesDatabase.Schema

    @Provides
    @GraphPrivate
    @SingleIn(AppScope::class)
    internal fun dbFileName(): String = DB_FILE_NAME

    @Provides
    @GraphPrivate
    @SingleIn(AppScope::class)
    internal fun sqlDriver(driverFactory: DriverFactory): SqlDriver = driverFactory.create()

    @Provides
    @GraphPrivate
    @SingleIn(AppScope::class)
    internal fun database(sqlDriver: SqlDriver): OtpEntriesDatabase = OtpEntriesDatabase(sqlDriver)

    @Provides
    @GraphPrivate
    @SingleIn(AppScope::class)
    internal fun codeEntriesQueries(database: OtpEntriesDatabase): OtpEntriesQueries = database.otpEntriesQueries

    @Provides
    @SingleIn(AppScope::class)
    fun idGenerator(): IdGenerator = UuidIdGenerator()
}
