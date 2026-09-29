package by.overpas.notes.feature.add.note

import by.overpas.notes.core.db.NotesDb
import by.overpas.notes.feature.add.note.di.AddNoteAppDependencies
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.main.store.DefaultStoreFactory
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers

class FakeAddNoteAppDependencies(
    override val storeFactory: StoreFactory = DefaultStoreFactory(),
    override val mainDispatcher: CoroutineDispatcher = Dispatchers.Main.immediate,
    override val notesDb: NotesDb = FakeNotesDb(),
) : AddNoteAppDependencies
