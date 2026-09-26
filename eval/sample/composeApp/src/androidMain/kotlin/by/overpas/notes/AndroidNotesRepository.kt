package by.overpas.notes

import android.content.Context
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import by.overpas.notes.db.NotesDatabase

fun createNotesRepository(context: Context): SqlDelightNotesRepository =
    SqlDelightNotesRepository(
        AndroidSqliteDriver(NotesDatabase.Schema, context, DB_FILE_NAME),
    )
