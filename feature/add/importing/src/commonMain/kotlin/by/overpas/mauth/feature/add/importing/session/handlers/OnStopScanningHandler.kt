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
internal class OnStopScanningHandler :
    IntentHandler<State, Message, Action, Label, Intent.OnStopScanning> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnStopScanning,
    ) {
        when {
            state.isMissingCodesShown -> dispatch(Message.MissingCodesHidden)
            state.batches.isEmpty() -> publish(Label.CloseScanner)
            state.batches.size >= state.batchSize -> forward(Action.PrepareReview)
            else -> dispatch(Message.MissingCodesShown)
        }
    }
}
