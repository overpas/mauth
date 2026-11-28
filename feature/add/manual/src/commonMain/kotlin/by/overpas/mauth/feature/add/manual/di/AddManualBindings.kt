package by.overpas.mauth.feature.add.manual.di

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.add.manual.AddManualComponent
import by.overpas.mauth.feature.add.manual.AddManualStore.Action
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.DefaultAddManualComponent
import by.overpas.mauth.feature.add.manual.handlers.CheckInputHandler
import by.overpas.mauth.feature.add.manual.handlers.CheckSecretLengthHandler
import by.overpas.mauth.feature.add.manual.handlers.OnAdditionalPropertiesClickHandler
import by.overpas.mauth.feature.add.manual.handlers.OnBackClickHandler
import by.overpas.mauth.feature.add.manual.handlers.OnCounterChangeHandler
import by.overpas.mauth.feature.add.manual.handlers.OnDigitsChangeHandler
import by.overpas.mauth.feature.add.manual.handlers.OnHashingAlgorithmChangeHandler
import by.overpas.mauth.feature.add.manual.handlers.OnIssuerChangeHandler
import by.overpas.mauth.feature.add.manual.handlers.OnNameChangeHandler
import by.overpas.mauth.feature.add.manual.handlers.OnNoteChangeHandler
import by.overpas.mauth.feature.add.manual.handlers.OnPeriodChangeHandler
import by.overpas.mauth.feature.add.manual.handlers.OnSaveClickHandler
import by.overpas.mauth.feature.add.manual.handlers.OnSecretChangeHandler
import by.overpas.mauth.feature.add.manual.handlers.OnTypeChangeHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

@BindingContainer
internal interface AddManualBindings {

    @Binds
    val DefaultAddManualComponent.Factory.bind: AddManualComponent.Factory

    @Binds
    @IntoMap
    @ClassKey(Intent.OnNameChange::class)
    val OnNameChangeHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnIssuerChange::class)
    val OnIssuerChangeHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnSecretChange::class)
    val OnSecretChangeHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnNoteChange::class)
    val OnNoteChangeHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnAdditionalPropertiesClick::class)
    val OnAdditionalPropertiesClickHandler.bind:
        IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnTypeChange::class)
    val OnTypeChangeHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnHashingAlgorithmChange::class)
    val OnHashingAlgorithmChangeHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnPeriodChange::class)
    val OnPeriodChangeHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnCounterChange::class)
    val OnCounterChangeHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnDigitsChange::class)
    val OnDigitsChangeHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnSaveClick::class)
    val OnSaveClickHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnBackClick::class)
    val OnBackClickHandler.bind: IntentHandler<State, Message, Action, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Action.CheckSecretLength::class)
    val CheckSecretLengthHandler.bind: ActionHandler<State, Message, Action, Label, Action>

    @Binds
    @IntoMap
    @ClassKey(Action.CheckInput::class)
    val CheckInputHandler.bind: ActionHandler<State, Message, Action, Label, Action>
}
