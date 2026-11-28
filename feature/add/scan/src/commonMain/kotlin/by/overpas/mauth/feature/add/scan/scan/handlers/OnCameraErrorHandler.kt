package by.overpas.mauth.feature.add.scan.scan.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.add.scan.ScanNotice
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Action
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Intent
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Label
import by.overpas.mauth.feature.add.scan.scan.ScanStore.Message
import by.overpas.mauth.feature.add.scan.scan.ScanStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnCameraErrorHandler :
    IntentHandler<State, Message, Action, Label, Intent.OnCameraError> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnCameraError,
    ) {
        dispatch(Message.NoticeShown(ScanNotice.CameraError))
    }
}
