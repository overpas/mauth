package by.overpas.mauth.feature.edit.account.handlers

import by.overpas.mauth.core.arch.mvi.ActionHandler
import by.overpas.mauth.core.arch.mvi.SafeCoroutineExecutorScope
import by.overpas.mauth.feature.edit.account.EditAccountStore.Action
import by.overpas.mauth.feature.edit.account.EditAccountStore.Label
import by.overpas.mauth.feature.edit.account.EditAccountStore.Message
import by.overpas.mauth.feature.edit.account.EditAccountStore.State
import dev.zacsweers.metro.Inject
import kotlinx.coroutines.launch

@Inject
internal class CheckInputHandler :
    ActionHandler<State, Message, Action, Label, Action.CheckInput> {

    override fun SafeCoroutineExecutorScope<State, Message, Action, Label>.handle(
        event: Action.CheckInput,
    ) {
        launch {
            val current = state
            val isChanged = current.name != current.storedName ||
                current.issuer != current.storedIssuer ||
                current.note != current.storedNote
            safeDispatch(
                Message.InputChecked(
                    isSaveEnabled = current.isLoaded && isChanged && current.name.isNotBlank(),
                ),
            )
        }
    }
}
