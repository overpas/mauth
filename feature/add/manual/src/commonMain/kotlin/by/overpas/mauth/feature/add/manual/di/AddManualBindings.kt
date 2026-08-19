package by.overpas.mauth.feature.add.manual.di

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.feature.add.manual.AddManualComponent
import by.overpas.mauth.feature.add.manual.AddManualStore.Intent
import by.overpas.mauth.feature.add.manual.AddManualStore.Label
import by.overpas.mauth.feature.add.manual.AddManualStore.Message
import by.overpas.mauth.feature.add.manual.AddManualStore.State
import by.overpas.mauth.feature.add.manual.DefaultAddManualComponent
import by.overpas.mauth.feature.add.manual.handlers.OnAdditionalPropsClickIntentHandler
import by.overpas.mauth.feature.add.manual.handlers.OnCounterChangeIntentHandler
import by.overpas.mauth.feature.add.manual.handlers.OnDigitsChangeIntentHandler
import by.overpas.mauth.feature.add.manual.handlers.OnHashingAlgorithmChangeIntentHandler
import by.overpas.mauth.feature.add.manual.handlers.OnIssuerChangeIntentHandler
import by.overpas.mauth.feature.add.manual.handlers.OnNameChangeIntentHandler
import by.overpas.mauth.feature.add.manual.handlers.OnNoteChangeIntentHandler
import by.overpas.mauth.feature.add.manual.handlers.OnPeriodChangeIntentHandler
import by.overpas.mauth.feature.add.manual.handlers.OnSaveClickIntentHandler
import by.overpas.mauth.feature.add.manual.handlers.OnSecretChangeIntentHandler
import by.overpas.mauth.feature.add.manual.handlers.OnTypeChangeIntentHandler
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
    abstract val OnNameChangeIntentHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnIssuerChange::class)
    abstract val OnIssuerChangeIntentHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnSecretChange::class)
    abstract val OnSecretChangeIntentHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnNoteChange::class)
    abstract val OnNoteChangeIntentHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnAdditionalPropsClick::class)
    abstract val OnAdditionalPropsClickIntentHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnTypeChange::class)
    abstract val OnTypeChangeIntentHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnHashingAlgorithmChange::class)
    abstract val OnHashingAlgorithmChangeIntentHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnPeriodChange::class)
    abstract val OnPeriodChangeIntentHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnCounterChange::class)
    abstract val OnCounterChangeIntentHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnDigitsChange::class)
    abstract val OnDigitsChangeIntentHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnSaveClick::class)
    abstract val OnSaveClickIntentHandler.bind: IntentHandler<State, Message, Nothing, Label, Intent>
}
