package by.overpas.mauth.core.camera.access.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.camera.access.CameraAccessStep
import by.overpas.mauth.core.camera.access.CameraAccessStore.Intent
import by.overpas.mauth.core.camera.access.CameraAccessStore.Label
import by.overpas.mauth.core.camera.access.CameraAccessStore.Message
import by.overpas.mauth.core.camera.access.CameraAccessStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnAccessResultHandler :
    IntentHandler<State, Message, Nothing, Label, Intent.OnAccessResult> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnAccessResult,
    ) {
        dispatch(Message.AccessAnswered)
        if (event.isGranted) {
            state.requestKey?.let { requestKey -> publish(Label.AccessGranted(requestKey)) }
        } else {
            dispatch(Message.StepShown(CameraAccessStep.Off))
        }
    }
}
