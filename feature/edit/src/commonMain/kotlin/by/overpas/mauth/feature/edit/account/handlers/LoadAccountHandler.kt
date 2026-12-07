package by.overpas.mauth.feature.edit.account.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.db.get
import by.overpas.mauth.feature.edit.account.EditAccountStore.Action
import by.overpas.mauth.feature.edit.account.EditAccountStore.Label
import by.overpas.mauth.feature.edit.account.EditAccountStore.Message
import by.overpas.mauth.feature.edit.account.EditAccountStore.State
import by.overpas.mauth.feature.edit.account.EditAccountStore.StoredAccount
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class LoadAccountHandler(private val otpDb: OtpDb) :
    ActionHandler<State, Message, Action, Label, Action.Load> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.Load,
    ) {
        launch {
            val accountId = state.accountId
            val account = otpDb.get(accountId)
            if (account != null) {
                safeDispatch(
                    Message.Loaded(
                        StoredAccount(
                            name = account.name.orEmpty(),
                            issuer = account.issuer.orEmpty(),
                            note = account.note.orEmpty(),
                        ),
                    ),
                )
                safeForward(Action.CheckInput)
            } else {
                safePublish(Label.NavigateBack)
            }
        }
    }
}
