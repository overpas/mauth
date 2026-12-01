package by.overpas.mauth.core.lock.confirmation

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Intent
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Label
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.Message
import by.overpas.mauth.core.lock.confirmation.ConfirmationStore.State
import by.overpas.mauth.core.lock.confirmation.handlers.OnPromptResultHandler
import by.overpas.mauth.core.lock.confirmation.handlers.OnRequestHandler
import dev.zacsweers.metro.BindingContainer
import dev.zacsweers.metro.Binds
import dev.zacsweers.metro.ClassKey
import dev.zacsweers.metro.IntoMap

@BindingContainer
abstract class ConfirmationBindings {

    @Binds
    internal abstract val DefaultConfirmationComponent.Factory.bind: ConfirmationComponent.Factory

    @Binds
    internal abstract val DefaultConfirmationRequests.Factory.bind: ConfirmationRequests.Factory

    @Binds
    internal abstract val ConfirmationStore.Factory.bind: ConfirmationStoreFactory

    @Binds
    @IntoMap
    @ClassKey(Intent.OnRequest::class)
    internal abstract val OnRequestHandler.bind:
        IntentHandler<State, Message, Nothing, Label, Intent>

    @Binds
    @IntoMap
    @ClassKey(Intent.OnPromptResult::class)
    internal abstract val OnPromptResultHandler.bind:
        IntentHandler<State, Message, Nothing, Label, Intent>
}
