package by.overpas.mauth.feature.accounts.add.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Intent
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Label
import by.overpas.mauth.feature.accounts.add.AccountAddStore.Message
import by.overpas.mauth.feature.accounts.add.AccountAddStore.State
import dev.zacsweers.metro.Inject

@Inject
internal class OnCameraSheetDismissHandler :
    IntentHandler<State, Message, Nothing, Label, Intent.OnCameraSheetDismiss> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(
        event: Intent.OnCameraSheetDismiss,
    ) {
        dispatch(Message.SheetClosed)
    }
}
