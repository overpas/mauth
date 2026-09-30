package by.overpas.notes.core.db.di

import app.cash.sqldelight.db.QueryResult
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.db.SqlSchema
import by.overpas.mauth.core.arch.di.IoDispatcher
import by.overpas.notes.core.db.DriverFactory
import by.overpas.notes.core.db.NoteEntriesQueries
import by.overpas.notes.core.db.NotesDatabase
import by.overpas.notes.core.db.NotesDb
import by.overpas.notes.core.db.SqliteNotesDb
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.ContributesTo
import dev.zacsweers.metro.GraphPrivate
import dev.zacsweers.metro.Provides
import dev.zacsweers.metro.SingleIn
import kotlinx.coroutines.CoroutineDispatcher

private const val DB_FILE_NAME = "notes.db"

@BindingContainer
@ContributesTo(AppScope::class)
object DbProviders {

    @Provides
    @GraphPrivate
    @SingleIn(AppScope::class)
    internal fun schema(): SqlSchema<QueryResult.Value<Unit>> =
        NotesDatabase.Schema

    @Provides
    @GraphPrivate
    internal fun fileName(): String =
        DB_FILE_NAME

    @Provides
    @GraphPrivate
    @SingleIn(AppScope::class)
    internal fun sqlDriver(driverFactory: DriverFactory): SqlDriver =
        driverFactory.create()

    @Provides
    @GraphPrivate
    @SingleIn(AppScope::class)
    internal fun database(sqlDriver: SqlDriver): NotesDatabase =
        NotesDatabase(sqlDriver)

    @Provides
    @GraphPrivate
    @SingleIn(AppScope::class)
    internal fun queries(database: NotesDatabase): NoteEntriesQueries =
        database.noteEntriesQueries

    @Provides
    @SingleIn(AppScope::class)
    fun notes(
        queries: NoteEntriesQueries,
        @IoDispatcher ioDispatcher: CoroutineDispatcher,
    ): NotesDb =
        SqliteNotesDb(
            queries = queries,
            ioDispatcher = ioDispatcher,
        )
}
