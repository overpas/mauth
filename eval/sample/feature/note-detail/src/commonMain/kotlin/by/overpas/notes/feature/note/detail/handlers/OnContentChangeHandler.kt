package by.overpas.notes.feature.note.detail.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.notes.core.db.NotesDb
import by.overpas.notes.feature.note.detail.NoteDetailStore.Action
import by.overpas.notes.feature.note.detail.NoteDetailStore.Intent
import by.overpas.notes.feature.note.detail.NoteDetailStore.Label
import by.overpas.notes.feature.note.detail.NoteDetailStore.Message
import by.overpas.notes.feature.note.detail.NoteDetailStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnContentChangeHandler(private val notesDb: NotesDb) :
    IntentHandler<State, Message, Action, Label, Intent.OnContentChange> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnContentChange,
    ) {
        launch {
            safeDispatch(Message.ContentChanged(event.content))
            notesDb.update(id = state.noteId, content = event.content)
        }
    }
}
