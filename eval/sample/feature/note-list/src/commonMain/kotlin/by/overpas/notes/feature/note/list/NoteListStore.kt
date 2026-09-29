package by.overpas.notes.feature.note.list

import by.overpas.mauth.core.arch.di.MainDispatcher
import by.overpas.notes.feature.note.list.di.NoteListScope
import com.arkivanov.mvikotlin.core.store.Reducer
import com.arkivanov.mvikotlin.core.store.Store
import com.arkivanov.mvikotlin.core.store.StoreFactory
import com.arkivanov.mvikotlin.extensions.coroutines.coroutineBootstrapper
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.CoroutineDispatcher

internal object NoteListStore {

    internal val reducer = Reducer<State, Message> { message ->
        when (message) {
            is Message.NotesUpdated -> copy(notes = message.notes)
        }
    }

    sealed interface Intent {

        data class OnNoteClick(val noteId: Long) : Intent

        data object OnAddClick : Intent
    }

    sealed interface Action {

        data object ObserveNotes : Action
    }

    sealed interface Message {

        data class NotesUpdated(val notes: List<NoteItem>) : Message
    }

    sealed interface Label {

        data class OpenNote(val noteId: Long) : Label

        data object OpenAddNote : Label
    }

    data class State(val notes: List<NoteItem> = emptyList())

    @Inject
    @ContributesBinding(NoteListScope::class)
    internal class Factory(
        private val storeFactory: StoreFactory,
        @MainDispatcher private val mainDispatcher: CoroutineDispatcher,
        private val executorFactory: NoteListExecutorFactory,
    ) : NoteListStoreFactory {

        override fun create(): Store<Intent, State, Label> =
            storeFactory.create(
                name = "NoteListStore",
                initialState = State(),
                bootstrapper = coroutineBootstrapper(mainDispatcher) {
                    dispatch(Action.ObserveNotes)
                },
                executorFactory = executorFactory,
                reducer = reducer,
            )
    }
}
