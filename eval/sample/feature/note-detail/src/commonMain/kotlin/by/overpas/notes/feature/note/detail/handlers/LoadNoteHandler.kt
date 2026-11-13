package by.overpas.notes.feature.note.detail.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.notes.core.db.NotesDb
import by.overpas.notes.feature.note.detail.NoteDetailStore.Action
import by.overpas.notes.feature.note.detail.NoteDetailStore.Label
import by.overpas.notes.feature.note.detail.NoteDetailStore.Message
import by.overpas.notes.feature.note.detail.NoteDetailStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class LoadNoteHandler(private val notesDb: NotesDb) :
    ActionHandler<State, Message, Action, Label, Action.LoadNote> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.LoadNote,
    ) {
        launch {
            notesDb.get(state.noteId)?.let { note ->
                safeDispatch(Message.ContentLoaded(note.content))
            }
        }
    }
}
