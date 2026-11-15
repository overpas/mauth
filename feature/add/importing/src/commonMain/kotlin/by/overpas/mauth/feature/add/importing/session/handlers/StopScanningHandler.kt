package by.overpas.mauth.feature.add.importing.session.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Action
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Label
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Message
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Step
import dev.zacsweers.metro.Inject

@Inject
internal class StopScanningHandler :
    ActionHandler<State, Message, Action, Label, Action.StopScanning> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.StopScanning,
    ) {
        when {
            state.isMissingCodesShown -> dispatch(Message.MissingCodesHidden)
            state.batches.isEmpty() -> dispatch(Message.StepChanged(Step.GoogleSteps))
            state.batches.size >= state.batchSize -> forward(Action.PrepareReview)
            else -> dispatch(Message.MissingCodesShown)
        }
    }
}
