package by.overpas.notes.feature.note.detail.di

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.notes.core.db.NotesDb
import com.arkivanov.mvikotlin.core.store.StoreFactory
import kotlinx.coroutines.CoroutineDispatcher

interface NoteDetailAppDependencies {

    val storeFactory: StoreFactory

    @MainDispatcher
    val mainDispatcher: CoroutineDispatcher

    val notesDb: NotesDb
}
