package by.overpas.notes.feature.add.note.di

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.notes.feature.add.note.AddNoteComponent
import by.overpas.notes.feature.add.note.AddNoteStore.Intent
import by.overpas.notes.feature.add.note.AddNoteStore.Label
import by.overpas.notes.feature.add.note.AddNoteStore.Message
import by.overpas.notes.feature.add.note.AddNoteStore.State
import by.overpas.notes.feature.add.note.DefaultAddNoteComponent
import by.overpas.notes.feature.add.note.handlers.OnContentChangeHandler
import by.overpas.notes.feature.add.note.handlers.OnDismissHandler
import by.overpas.notes.feature.add.note.handlers.OnSaveClickHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

@BindingContainer
internal interface AddNoteBindings {

    @Binds
    val DefaultAddNoteComponent.Factory.bind: AddNoteComponent.Factory

    @Binds
    @IntoMap
    @ClassKey(Intent.OnContentChange::class)
    val OnContentChangeHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnSaveClick::class)
    val OnSaveClickHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnDismiss::class)
    val OnDismissHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>
}
