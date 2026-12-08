package by.overpas.mauth.feature.edit.account.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.edit.account.EditAccountStore.Action
import by.overpas.mauth.feature.edit.account.EditAccountStore.Intent
import by.overpas.mauth.feature.edit.account.EditAccountStore.Label
import by.overpas.mauth.feature.edit.account.EditAccountStore.Message
import by.overpas.mauth.feature.edit.account.EditAccountStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnIssuerChangeHandler :
    IntentHandler<State, Message, Action, Label, Intent.OnIssuerChange> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnIssuerChange,
    ) {
        launch {
            safeDispatch(Message.IssuerChanged(event.issuer))
            safeForward(Action.CheckInput)
        }
    }
}
