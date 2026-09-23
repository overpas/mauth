package by.overpas.notes

import androidx.compose.ui.window.ComposeUIViewController
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import by.overpas.notes.db.NotesDatabase

fun createNotesRepository(): NotesRepository = SqlDelightNotesRepository(
    NativeSqliteDriver(NotesDatabase.Schema, DB_FILE_NAME),
)

@Suppress("FunctionNaming")
fun MainViewController() = ComposeUIViewController {
    NotesApp(repository)
}

private val repository by lazy { createNotesRepository() }
