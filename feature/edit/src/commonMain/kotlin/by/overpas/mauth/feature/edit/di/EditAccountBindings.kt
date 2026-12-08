package by.overpas.mauth.feature.edit.di

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.edit.DefaultEditAccountComponent
import by.overpas.mauth.feature.edit.EditAccountComponent
import by.overpas.mauth.feature.edit.account.EditAccountStore.Action
import by.overpas.mauth.feature.edit.account.EditAccountStore.Intent
import by.overpas.mauth.feature.edit.account.EditAccountStore.Label
import by.overpas.mauth.feature.edit.account.EditAccountStore.Message
import by.overpas.mauth.feature.edit.account.EditAccountStore.State
import by.overpas.mauth.feature.edit.account.handlers.CheckInputHandler
import by.overpas.mauth.feature.edit.account.handlers.LoadAccountHandler
import by.overpas.mauth.feature.edit.account.handlers.OnBackClickHandler
import by.overpas.mauth.feature.edit.account.handlers.OnIssuerChangeHandler
import by.overpas.mauth.feature.edit.account.handlers.OnNameChangeHandler
import by.overpas.mauth.feature.edit.account.handlers.OnNoteChangeHandler
import by.overpas.mauth.feature.edit.account.handlers.OnSaveClickHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

private typealias EditIntentHandler = IntentHandler<State, Message, Action, Label, Intent>

private typealias EditActionHandler = ActionHandler<State, Message, Action, Label, Action>

@BindingContainer
internal interface EditAccountBindings {

    @Binds
    val DefaultEditAccountComponent.Factory.bind: EditAccountComponent.Factory

    @Binds
    @IntoMap
    @ClassKey(Intent.OnNameChange::class)
    val OnNameChangeHandler.bind: EditIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnIssuerChange::class)
    val OnIssuerChangeHandler.bind: EditIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnNoteChange::class)
    val OnNoteChangeHandler.bind: EditIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnSaveClick::class)
    val OnSaveClickHandler.bind: EditIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Intent.OnBackClick::class)
    val OnBackClickHandler.bind: EditIntentHandler

    @Binds
    @IntoMap
    @ClassKey(Action.Load::class)
    val LoadAccountHandler.bind: EditActionHandler

    @Binds
    @IntoMap
    @ClassKey(Action.CheckInput::class)
    val CheckInputHandler.bind: EditActionHandler
}
