package by.overpas.notes.feature.note.detail.di

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.notes.feature.note.detail.DefaultNoteDetailComponent
import by.overpas.notes.feature.note.detail.NoteDetailComponent
import by.overpas.notes.feature.note.detail.NoteDetailStore.Action
import by.overpas.notes.feature.note.detail.NoteDetailStore.Intent
import by.overpas.notes.feature.note.detail.NoteDetailStore.Label
import by.overpas.notes.feature.note.detail.NoteDetailStore.Message
import by.overpas.notes.feature.note.detail.NoteDetailStore.State
import by.overpas.notes.feature.note.detail.handlers.LoadNoteHandler
import by.overpas.notes.feature.note.detail.handlers.OnBackClickHandler
import by.overpas.notes.feature.note.detail.handlers.OnContentChangeHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

@BindingContainer
internal interface NoteDetailBindings {

    @Binds
    val DefaultNoteDetailComponent.Factory.bind: NoteDetailComponent.Factory

    @Binds
    @IntoMap
    @ClassKey(Intent.OnContentChange::class)
    val OnContentChangeHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnBackClick::class)
    val OnBackClickHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Action.LoadNote::class)
    val LoadNoteHandler.bind: ActionHandler<State, Message, Action, Label, Action>
}
