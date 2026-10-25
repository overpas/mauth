package by.overpas.mauth.core.camera.access.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.camera.access.CameraAccessStore.Intent
import by.overpas.mauth.core.camera.access.CameraAccessStore.Label
import by.overpas.mauth.core.camera.access.CameraAccessStore.Message
import by.overpas.mauth.core.camera.access.CameraAccessStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnEnterManuallyClickHandler :
    IntentHandler<State, Message, Nothing, Label, Intent.OnEnterManuallyClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnEnterManuallyClick,
    ) {
        dispatch(Message.StepClosed)
        publish(Label.NavigateToAddManually)
    }
}
