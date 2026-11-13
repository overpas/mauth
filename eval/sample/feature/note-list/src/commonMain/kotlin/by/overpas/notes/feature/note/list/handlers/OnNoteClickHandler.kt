package by.overpas.notes.feature.note.list.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.notes.feature.note.list.NoteListStore.Action
import by.overpas.notes.feature.note.list.NoteListStore.Intent
import by.overpas.notes.feature.note.list.NoteListStore.Label
import by.overpas.notes.feature.note.list.NoteListStore.Message
import by.overpas.notes.feature.note.list.NoteListStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnNoteClickHandler :
    IntentHandler<State, Message, Action, Label, Intent.OnNoteClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnNoteClick,
    ) {
        publish(Label.OpenNote(event.noteId))
    }
}
