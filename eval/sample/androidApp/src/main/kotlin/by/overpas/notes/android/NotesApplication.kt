package by.overpas.notes.android

import android.app.Application
import by.overpas.notes.NotesRepository
import by.overpas.notes.createNotesRepository

class NotesApplication : Application() {

    val repository: NotesRepository by lazy { createNotesRepository(this) }
}
