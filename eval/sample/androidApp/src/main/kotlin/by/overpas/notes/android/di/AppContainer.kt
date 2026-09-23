package by.overpas.notes.android.di

import android.content.Context
import by.overpas.notes.NotesRepository
import by.overpas.notes.createNotesRepository

class AppContainer(context: Context) {

    val repository: NotesRepository by lazy { createNotesRepository(context) }
}
