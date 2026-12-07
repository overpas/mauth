package by.overpas.mauth.feature.edit.account.handlers

import by.overpas.mauth.core.arch.mvi.IntentHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.core.db.OtpDb
import by.overpas.mauth.core.db.get
import by.overpas.mauth.feature.edit.account.EditAccountStore.Action
import by.overpas.mauth.feature.edit.account.EditAccountStore.Intent
import by.overpas.mauth.feature.edit.account.EditAccountStore.Label
import by.overpas.mauth.feature.edit.account.EditAccountStore.Message
import by.overpas.mauth.feature.edit.account.EditAccountStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch

@Inject
internal class OnSaveClickHandler(private val otpDb: OtpDb) :
    IntentHandler<State, Message, Action, Label, Intent.OnSaveClick> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Intent.OnSaveClick,
    ) {
        launch {
            val current = state
            if (current.isSaveEnabled) {
                flow { emit(save(current)) }
                    .catch { safeDispatch(Message.SaveFailed) }
                    .collect { label -> safePublish(label) }
            }
        }
    }

    private suspend fun save(current: State): Label {
        val account = otpDb.get(current.accountId)
        return if (account == null) {
            Label.NavigateBack
        } else {
            otpDb.update(
                account.copy(
                    name = current.name,
                    issuer = current.issuer.ifBlank { null },
                    note = current.note.ifBlank { null },
                ),
            )
            Label.Saved(current.accountId)
        }
    }
}
