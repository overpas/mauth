package by.overpas.mauth.feature.accounts.add.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.platform.CameraAccess
import by.overpas.mauth.core.platform.CameraAccessStatus
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Intent
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Label
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Message
import by.overpas.mauth.feature.accounts.add.AccountAddStore.State
import by.overpas.mauth.feature.accounts.add.AddSheet
import dev.zacsweers.metro.Inject

@Inject
internal class OnScanClickHandler(private val cameraAccess: CameraAccess) :
    IntentHandler<State, Message, Nothing, Label, Intent.OnScanClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(event: Intent.OnScanClick) {
        dispatch(Message.MenuClosed)
        when (cameraAccess.status()) {
            CameraAccessStatus.Granted -> {
                publish(Label.OpenScanner)
            }

            CameraAccessStatus.NotAsked -> {
                dispatch(Message.SheetShown(AddSheet.CameraRationale))
            }

            CameraAccessStatus.Denied -> {
                dispatch(Message.SheetShown(AddSheet.CameraOff))
            }
        }
    }
}
