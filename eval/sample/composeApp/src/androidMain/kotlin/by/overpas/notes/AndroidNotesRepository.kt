package by.overpas.notes

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import by.overpas.notes.db.NotesDatabase

@Suppress("MissingUseCall")
fun createNotesRepository(context: Context): NotesRepository = SqlDelightNotesRepository(
    AndroidSqliteDriver(NotesDatabase.Schema, context, DB_FILE_NAME),
)
