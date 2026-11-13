package by.overpas.mauth.core.camera.access.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.camera.access.CameraAccessStep
import by.overpas.mauth.core.camera.access.CameraAccessStore.Intent
import by.overpas.mauth.core.camera.access.CameraAccessStore.Label
import by.overpas.mauth.core.camera.access.CameraAccessStore.Message
import by.overpas.mauth.core.camera.access.CameraAccessStore.State
import by.overpas.mauth.core.platform.CameraAccess
import by.overpas.mauth.core.platform.CameraAccessStatus
import dev.zacsweers.metro.Inject

@Inject
internal class OnScanClickHandler(private val cameraAccess: CameraAccess) :
    IntentHandler<State, Message, Nothing, Label, Intent.OnScanClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnScanClick,
    ) {
        dispatch(Message.RequestKeyChanged(event.requestKey))
        when (cameraAccess.status()) {
            CameraAccessStatus.Granted -> {
                publish(Label.AccessGranted(event.requestKey))
            }

            CameraAccessStatus.NotAsked -> {
                dispatch(Message.StepShown(CameraAccessStep.Rationale))
            }

            CameraAccessStatus.Denied -> {
                dispatch(Message.StepShown(CameraAccessStep.Off))
            }
        }
    }
}
