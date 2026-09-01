package by.overpas.mauth.feature.add.manual.di

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.add.manual.AddManualComponent
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.DefaultAddManualComponent
import by.overpas.mauth.feature.add.manual.handlers.OnAdditionalPropertiesClickHandler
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
internal abstract class AddManualBindings {

    @Binds
    abstract val DefaultAddManualComponent.Factory.bind: AddManualComponent.Factory

    @Binds
    @IntoMap
    @ClassKey(Intent.OnNameChange::class)
    abstract val OnNameChangeHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnIssuerChange::class)
    abstract val OnIssuerChangeHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnSecretChange::class)
    abstract val OnSecretChangeHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnNoteChange::class)
    abstract val OnNoteChangeHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnAdditionalPropertiesClick::class)
    abstract val OnAdditionalPropertiesClickHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnTypeChange::class)
    abstract val OnTypeChangeHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnHashingAlgorithmChange::class)
    abstract val OnHashingAlgorithmChangeHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnPeriodChange::class)
    abstract val OnPeriodChangeHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnCounterChange::class)
    abstract val OnCounterChangeHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnDigitsChange::class)
    abstract val OnDigitsChangeHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnSaveClick::class)
    abstract val OnSaveClickHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>
}
