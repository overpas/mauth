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
internal class OnCameraAccessGrantedHandler :
    IntentHandler<State, Message, Action, Label, Intent.OnCameraAccessGranted> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnCameraAccessGranted,
    ) {
        if (state.step == Step.GoogleSteps) {
            dispatch(Message.StepChanged(Step.TransferScanner))
        }
    }
}
