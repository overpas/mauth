package by.overpas.notes.feature.note.list.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.notes.core.db.NotesDb
import by.overpas.notes.feature.note.list.NoteItem
import by.overpas.notes.feature.note.list.NoteListStore.Action
import by.overpas.notes.feature.note.list.NoteListStore.Label
import by.overpas.notes.feature.note.list.NoteListStore.Message
import by.overpas.notes.feature.note.list.NoteListStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class ObserveNotesHandler(private val notesDb: NotesDb) :
    ActionHandler<State, Message, Action, Label, Action.ObserveNotes> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.ObserveNotes,
    ) {
        launch {
            notesDb.all().collect { notes ->
                safeDispatch(
                    Message.NotesUpdated(
                        notes.map { note -> NoteItem(id = note.id, content = note.content) },
                    ),
                )
            }
        }
    }
}
