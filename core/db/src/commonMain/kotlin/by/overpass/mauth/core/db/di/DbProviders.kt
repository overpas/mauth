package by.overpass.mauth.core.db.di

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import by.overpass.mauth.core.db.DriverFactory
import by.overpass.mauth.core.db.OtpEntriesDatabase
import by.overpass.mauth.core.db.OtpEntriesQueries
import dev.zacsweers.metro.Provides

private const val DB_FILE_NAME = "otp_entries.db"

internal interface DbProviders {

    @Provides
    fun schema(): SqlSchema<QueryResult.Value<Unit>> =
        OtpEntriesDatabase.Schema

    @Provides
    fun dbFileName(): String =
        DB_FILE_NAME

    @Provides
    fun sqlDriver(driverFactory: DriverFactory): SqlDriver =
        driverFactory.create()

    @Provides
    fun database(sqlDriver: SqlDriver): OtpEntriesDatabase =
        OtpEntriesDatabase(sqlDriver)

    @Provides
    fun codeEntriesQueries(database: OtpEntriesDatabase): OtpEntriesQueries =
        database.otpEntriesQueries
}
