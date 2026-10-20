package by.overpas.mauth.feature.accounts.add.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Intent
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Label
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Message
import by.overpas.mauth.feature.accounts.add.AccountAddStore.State
import by.overpas.mauth.feature.accounts.add.AddSheet
import dev.zacsweers.metro.Inject

@Inject
internal class OnCameraAccessResultHandler :
    IntentHandler<State, Message, Nothing, Label, Intent.OnCameraAccessResult> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnCameraAccessResult,
    ) {
        dispatch(Message.CameraAccessAnswered)
        if (event.isGranted) {
            publish(Label.OpenScanner)
        } else {
            dispatch(Message.SheetShown(AddSheet.CameraOff))
        }
    }
}
