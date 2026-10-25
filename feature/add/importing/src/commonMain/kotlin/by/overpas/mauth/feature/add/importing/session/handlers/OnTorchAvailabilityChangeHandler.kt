package by.overpas.mauth.feature.add.importing.session.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Action
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Intent
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Label
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Message
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnTorchAvailabilityChangeHandler :
    IntentHandler<State, Message, Action, Label, Intent.OnTorchAvailabilityChange> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnTorchAvailabilityChange,
    ) {
        dispatch(Message.TorchAvailabilityChanged(event.isAvailable))
    }
}
