package by.overpas.notes.feature.note.detail

import by.overpas.notes.core.db.NotesDb
import by.overpas.notes.feature.note.detail.di.NoteDetailAppDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class FakeNoteDetailAppDependencies(
    override val storeFactory: StoreFactory = DefaultStoreFactory(),
    override val mainDispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    override val notesDb: NotesDb = FakeNotesDb(),
) : NoteDetailAppDependencies
