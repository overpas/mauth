package by.overpas.notes.feature.add.note.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.notes.feature.add.note.AddNoteStore.Intent
import by.overpas.notes.feature.add.note.AddNoteStore.Label
import by.overpas.notes.feature.add.note.AddNoteStore.Message
import by.overpas.notes.feature.add.note.AddNoteStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnContentChangeHandler :
    IntentHandler<State, Message, Nothing, Label, Intent.OnContentChange> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnContentChange,
    ) {
        launch {
            safeDispatch(Message.ContentChanged(event.content))
        }
    }
}
