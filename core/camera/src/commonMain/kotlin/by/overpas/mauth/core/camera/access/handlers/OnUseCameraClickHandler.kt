package by.overpas.mauth.core.camera.access.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.camera.access.CameraAccessStore.Intent
import by.overpas.mauth.core.camera.access.CameraAccessStore.Label
import by.overpas.mauth.core.camera.access.CameraAccessStore.Message
import by.overpas.mauth.core.camera.access.CameraAccessStore.State
import by.overpas.mauth.core.platform.CameraAccess
import dev.zacsweers.metro.Inject

@Inject
internal class OnUseCameraClickHandler(private val cameraAccess: CameraAccess) :
    IntentHandler<State, Message, Nothing, Label, Intent.OnUseCameraClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnUseCameraClick,
    ) {
        cameraAccess.markAsked()
        dispatch(Message.StepClosed)
        dispatch(Message.AccessRequested)
    }
}
