package by.overpas.notes.feature.note.detail.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.notes.feature.note.detail.NoteDetailStore.Action
import by.overpas.notes.feature.note.detail.NoteDetailStore.Intent
import by.overpas.notes.feature.note.detail.NoteDetailStore.Label
import by.overpas.notes.feature.note.detail.NoteDetailStore.Message
import by.overpas.notes.feature.note.detail.NoteDetailStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnBackClickHandler :
    IntentHandler<State, Message, Action, Label, Intent.OnBackClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnBackClick,
    ) {
        publish(Label.NavigateBack)
    }
}
