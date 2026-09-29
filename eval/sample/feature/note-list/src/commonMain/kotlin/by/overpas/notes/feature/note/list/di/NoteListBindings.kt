package by.overpas.notes.feature.note.list.di

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.notes.feature.note.list.DefaultNoteListComponent
import by.overpas.notes.feature.note.list.NoteListComponent
import by.overpas.notes.feature.note.list.NoteListStore.Action
import by.overpas.notes.feature.note.list.NoteListStore.Intent
import by.overpas.notes.feature.note.list.NoteListStore.Label
import by.overpas.notes.feature.note.list.NoteListStore.Message
import by.overpas.notes.feature.note.list.NoteListStore.State
import by.overpas.notes.feature.note.list.handlers.ObserveNotesHandler
import by.overpas.notes.feature.note.list.handlers.OnAddClickHandler
import by.overpas.notes.feature.note.list.handlers.OnNoteClickHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

@BindingContainer
internal interface NoteListBindings {

    @Binds
    val DefaultNoteListComponent.Factory.bind: NoteListComponent.Factory

    @Binds
    @IntoMap
    @ClassKey(Intent.OnNoteClick::class)
    val OnNoteClickHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnAddClick::class)
    val OnAddClickHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Action.ObserveNotes::class)
    val ObserveNotesHandler.bind: ActionHandler<State, Message, Action, Label, Action>
}
