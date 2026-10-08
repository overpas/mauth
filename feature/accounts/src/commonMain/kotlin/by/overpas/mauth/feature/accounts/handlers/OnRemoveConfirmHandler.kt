package by.overpas.mauth.feature.accounts.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.feature.accounts.AccountMenuStore.Intent
import by.overpas.mauth.feature.accounts.AccountMenuStore.Label
import by.overpas.mauth.feature.accounts.AccountMenuStore.Message
import by.overpas.mauth.feature.accounts.AccountMenuStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class OnRemoveConfirmHandler(private val otpDb: OtpDb) :
    IntentHandler<State, Message, Nothing, Label, Intent.OnRemoveConfirm> {

    override fun SafeCoroutineExecutorScope<State, Message, Nothing, Label>.handle(event: Intent.OnRemoveConfirm) {
        val accountId = state.confirmationAccountId
        if (accountId != null) {
            dispatch(Message.ConfirmationClosed)
            launch {
                otpDb.delete(accountId)
            }
        }
    }
}
