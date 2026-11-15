package by.overpas.mauth.feature.add.importing.session.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Action
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Intent
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Label
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Message
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Step
import dev.zacsweers.metro.Inject

@Inject
internal class OnBackClickHandler :
    IntentHandler<State, Message, Action, Label, Intent.OnBackClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnBackClick,
    ) {
        when (state.step) {
            Step.Pick -> {
                dispatch(Message.Cleared)
                publish(Label.Close)
            }

            Step.GoogleSteps -> {
                dispatch(Message.StepChanged(Step.Pick))
            }

            Step.TransferScanner -> {
                forward(Action.StopScanning)
            }

            Step.Review -> {
                dispatch(Message.StepChanged(Step.GoogleSteps))
            }
        }
    }
}
