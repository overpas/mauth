package by.overpas.mauth.feature.add.importing.session.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.platform.CameraAccess
import by.overpas.mauth.core.platform.CameraAccessStatus
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Action
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Intent
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Label
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Message
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.State
import by.overpas.mauth.feature.add.importing.session.ImportSessionStore.Step
import dev.zacsweers.metro.Inject

@Inject
internal class OnResumeHandler(private val cameraAccess: CameraAccess) :
    IntentHandler<State, Message, Action, Label, Intent.OnResume> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnResume,
    ) {
        if (state.step == Step.TransferScanner &&
            cameraAccess.status() != CameraAccessStatus.Granted
        ) {
            dispatch(Message.StepChanged(Step.GoogleSteps))
        }
    }
}
