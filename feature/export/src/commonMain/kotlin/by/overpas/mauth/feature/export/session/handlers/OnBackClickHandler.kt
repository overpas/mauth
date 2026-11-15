package by.overpas.mauth.feature.export.session.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.export.session.ExportSessionStore.Action
import by.overpas.mauth.feature.export.session.ExportSessionStore.Intent
import by.overpas.mauth.feature.export.session.ExportSessionStore.Label
import by.overpas.mauth.feature.export.session.ExportSessionStore.Message
import by.overpas.mauth.feature.export.session.ExportSessionStore.State
import by.overpas.mauth.feature.export.session.ExportSessionStore.Step
import dev.zacsweers.metro.Inject

@Inject
internal class OnBackClickHandler :
    IntentHandler<State, Message, Action, Label, Intent.OnBackClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnBackClick,
    ) {
        when {
            state.isWarningShown -> {
                dispatch(Message.WarningClosed)
            }

            state.step == Step.Choose -> {
                dispatch(Message.StepChanged(Step.Pick))
            }

            else -> {
                dispatch(Message.Cleared)
                publish(Label.Close)
            }
        }
    }
}
