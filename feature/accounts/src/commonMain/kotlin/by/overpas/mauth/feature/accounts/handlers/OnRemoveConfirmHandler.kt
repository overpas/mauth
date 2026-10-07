package by.overpas.mauth.feature.accounts.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.feature.accounts.AccountsStore.Action
import by.overpas.mauth.feature.accounts.AccountsStore.Intent
import by.overpas.mauth.feature.accounts.AccountsStore.Label
import by.overpas.mauth.feature.accounts.AccountsStore.Message
import by.overpas.mauth.feature.accounts.AccountsStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnRemoveConfirmHandler(private val otpDb: OtpDb) :
    IntentHandler<State, Message, Action, Label, Intent.OnRemoveConfirm> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(event: Intent.OnRemoveConfirm) {
        val accountId = state.confirmationAccountId
        if (accountId != null) {
            dispatch(Message.ConfirmationClosed)
            launch {
                otpDb.delete(accountId)
            }
        }
    }
}
