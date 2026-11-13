package by.overpas.mauth.feature.add.scan.scan.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.platform.CameraAccess
import by.overpas.mauth.core.platform.CameraAccessStatus
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Action
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Intent
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Label
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Message
import by.overpas.mauth.feature.add.scan.scan.ScanStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnResumeHandler(private val cameraAccess: CameraAccess) :
    IntentHandler<State, Message, Action, Label, Intent.OnResume> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnResume,
    ) {
        if (cameraAccess.status() != CameraAccessStatus.Granted) {
            publish(Label.Close)
        }
    }
}
