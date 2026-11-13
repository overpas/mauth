package by.overpas.notes.feature.add.note.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.notes.core.db.NotesDb
import by.overpas.notes.feature.add.note.AddNoteStore.Intent
import by.overpas.notes.feature.add.note.AddNoteStore.Label
import by.overpas.notes.feature.add.note.AddNoteStore.Message
import by.overpas.notes.feature.add.note.AddNoteStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnSaveClickHandler(private val notesDb: NotesDb) :
    IntentHandler<State, Message, Nothing, Label, Intent.OnSaveClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnSaveClick,
    ) {
        launch {
            notesDb.insert(state.content)
            safePublish(Label.Saved)
        }
    }
}
