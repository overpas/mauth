package by.overpas.notes

import androidx.compose.ui.window.ComposeUIViewController
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import by.overpas.notes.db.NotesDatabase

fun createNotesRepository(): SqlDelightNotesRepository = SqlDelightNotesRepository(
    NativeSqliteDriver(NotesDatabase.Schema, DB_FILE_NAME),
)

fun mainViewController() = ComposeUIViewController {
    NotesApp(repository)
}

private val repository by lazy { createNotesRepository() }
