package by.overpas.mauth.feature.accounts.add.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.platform.CameraAccess
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Intent
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Label
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Message
import by.overpas.mauth.feature.accounts.add.AccountAddStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnAddButtonClickHandler(private val cameraAccess: CameraAccess) :
    IntentHandler<State, Message, Nothing, Label, Intent.OnAddButtonClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(event: Intent.OnAddButtonClick) {
        if (cameraAccess.isSupported) {
            dispatch(Message.MenuOpened)
        } else {
            publish(Label.NavigateToAddManually)
        }
    }
}
